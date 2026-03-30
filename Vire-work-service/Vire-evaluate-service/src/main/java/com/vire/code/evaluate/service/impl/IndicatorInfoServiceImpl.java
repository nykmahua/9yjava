package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.config.ConfigValue;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.consts.OperatorType;
import com.vire.code.evaluate.entity.form.IndicatorInfoAddForm;
import com.vire.code.evaluate.entity.form.IndicatorInfoEditForm;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.IndicatorInfoVo;
import com.vire.code.evaluate.entity.vo.OperatorInfoVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.DataItemInfoMapper;
import com.vire.code.evaluate.mapper.IndicatorInfoMapper;
import com.vire.code.evaluate.service.IIndicatorInfoService;
import com.vire.code.evaluate.service.IIndicatorSystemNodeService;
import com.vire.code.evaluate.service.IIndicatorSystemService;
import com.vire.code.evaluate.service.IOperatorInfoService;
import com.vire.code.evaluate.utils.OperatorUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 指标信息 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
@RefreshScope
public class IndicatorInfoServiceImpl extends ServiceImpl<IndicatorInfoMapper, IndicatorInfo> implements IIndicatorInfoService {

    @Autowired
    private IOperatorInfoService operatorInfoService;

    @Autowired
    private IIndicatorSystemService systemService;

    @Autowired
    private IIndicatorSystemNodeService nodeService;

    @Autowired
    private DataItemInfoMapper dataItemInfoMapper;

    @Override
    public List<IndicatorInfoVo> getAll(Integer level, String key) {
        LambdaQueryWrapper<IndicatorInfo> queryWrapper = new QueryWrapper<IndicatorInfo>().lambda()
                .eq(level != null, IndicatorInfo::getLevel, level)
                .like(StringUtils.isNotBlank(key), IndicatorInfo::getName, key);
        List<IndicatorInfo> list = list(queryWrapper);
        return BeanUtil.copyToList(list, IndicatorInfoVo.class);
    }

    @Override
    public IndicatorInfo addIndicator(IndicatorInfoAddForm form) {
        //指标同名检查
        Integer count = lambdaQuery().eq(IndicatorInfo::getName, form.getName()).count();
        if (count > 0) {
            throw new EeServiceException("存在同名指标");
        }

        //新建指标
        IndicatorInfo indicatorInfo = new IndicatorInfo();
        BeanUtil.copyProperties(form, indicatorInfo);

        if (StringUtils.isNotBlank(form.getFormula())) {
            //设置为自定义类型
            indicatorInfo.setType(IndicatorInfoType.CUSTOM);
        }

        //三级指标需要自定义算子和基础算子
        if (form.getLevel() == IndicatorLevel.LEVEL3) {
            if (StringUtils.isNotBlank(form.getFormula())) {
                //新建算子
                OperatorInfo operatorInfo = new OperatorInfo();
                setOperatorPara(operatorInfo, form.getFormula(), form.getName(), form.getDataVariables());
                operatorInfoService.save(operatorInfo);
                //关联指标自定义算子
                indicatorInfo.setIndicatorOperatorId(operatorInfo.getId());
            }
        } else {
            indicatorInfo.setDataProperties(null);
        }

        save(indicatorInfo);

        return indicatorInfo;
    }

    @Override
    public void deleteIndicator(Integer id) {
        IndicatorInfo indicatorInfo = getById(id);
        if (Objects.equals(IndicatorInfoType.BASIC, indicatorInfo.getType())) {
            throw new EeServiceException("禁止删除基础指标");
        }
        //自定义指标，需要判断是否被指标体系所引用
        List<IndicatorSystem> indicatorSystemList = systemService.getByIndicatorId(id);
        if (indicatorSystemList.size() > 0) {
            throw new EeServiceException("指标被体系（" + indicatorSystemList.get(0).getName() + "）引用");
        }

        IndicatorInfo info = getById(id);
        //删除指标
        removeById(id);
        //删除指标对应自定义算子
        operatorInfoService.removeById(info.getIndicatorOperatorId());
    }

    @Override
    public void editIndicator(IndicatorInfoEditForm para) {
        Integer count = lambdaQuery().eq(IndicatorInfo::getName, para.getName())
                .ne(IndicatorInfo::getId, para.getId())
                .count();
        if (count > 0) {
            throw new EeServiceException("存在同名指标");
        }

        //查询指标
        IndicatorInfo oldIndicator = getById(para.getId());
        if (oldIndicator == null) {
            throw new EeServiceException("找不到该指标" + para.getId());
        }

        //更新所有引用的指标节点名称
        if (para.getName() != null && !oldIndicator.getName().equals(para.getName())) {
            nodeService.lambdaUpdate().set(IndicatorSystemNode::getName, para.getName())
                    .eq(IndicatorSystemNode::getIndicatorId, oldIndicator.getId())
                    .update();
        }

        //更新指标
        IndicatorInfo indicatorInfo = new IndicatorInfo();
        indicatorInfo.setId(oldIndicator.getId());
        indicatorInfo.setName(para.getName());
        indicatorInfo.setIndicatorType(para.getIndicatorType());
        indicatorInfo.setDescription(para.getDescription());
        indicatorInfo.setDataProperties(para.getDataProperties());
        indicatorInfo.setIndicatorOperatorId(para.getIndicatorOperatorId());
        indicatorInfo.setDataBinding(para.getDataBinding());
        updateById(indicatorInfo);

        //更新对应算子
        if (para.getFormula() != null && oldIndicator.getLevel() == IndicatorLevel.LEVEL3) {
            OperatorInfo oldOperator = oldIndicator.getIndicatorOperatorId() == null
                    ? null : operatorInfoService.getById(oldIndicator.getIndicatorOperatorId());

            OperatorInfo operatorInfo = new OperatorInfo();
            operatorInfo.setId(oldOperator == null ? null : oldOperator.getId());
            setOperatorPara(operatorInfo, para.getFormula(), oldIndicator.getName(), para.getDataVariables());

            operatorInfoService.updateById(operatorInfo);
        }

    }

    @Override
    public void editIndicatorTarget(IndicatorInfoEditForm para) {
        Integer count = lambdaQuery().eq(IndicatorInfo::getName, para.getName())
                .ne(IndicatorInfo::getId, para.getId())
                .count();
        if (count > 0) {
            throw new EeServiceException("存在同名指标");
        }

        //查询指标
        IndicatorInfo oldIndicator = getById(para.getId());
        if (oldIndicator == null) {
            throw new EeServiceException("找不到该指标" + para.getId());
        }

        //基础指标不能编辑
        if (oldIndicator.getType() == IndicatorInfoType.BASIC) {
            throw new EeServiceException("基础指标不能编辑");
        }

        //更新所有引用的指标节点名称
        if (!oldIndicator.getName().equals(para.getName())) {
            nodeService.lambdaUpdate().set(IndicatorSystemNode::getName, para.getName())
                    .eq(IndicatorSystemNode::getIndicatorId, oldIndicator.getId())
                    .update();
        }

        Integer operatorId = null;
        if (oldIndicator.getLevel() == IndicatorLevel.LEVEL3) {
            operatorId = createOrModifyOperator(para);
        }

        IndicatorInfo indicatorInfo = new IndicatorInfo();
        indicatorInfo.setId(oldIndicator.getId());
        indicatorInfo.setName(para.getName());
        indicatorInfo.setIndicatorType(para.getIndicatorType());
        indicatorInfo.setIndicatorOperatorId(operatorId);
        indicatorInfo.setDescription(para.getDescription());
        indicatorInfo.setDataProperties(para.getDataProperties());
        indicatorInfo.setDataBinding(oldIndicator.getDataBinding());
        updateById(indicatorInfo);
    }

    private int createOrModifyOperator(IndicatorInfoEditForm para) {
        if (para.getDataVariables() == null || para.getDataVariables().isEmpty()) {
            throw new EeServiceException("变量不能为空");
        }
        OperatorUtil.validateVariableNames(para.getDataVariables());

        IndicatorInfo originIndicator = baseMapper.selectById(para.getId());

        Integer operatorId = para.getIndicatorOperatorId();
        String formula = para.getFormula();
        if (StringUtils.isBlank(formula)) { // 脚本类型只需要绑定算子ID
            originIndicator.setIndicatorOperatorId(operatorId);
            return operatorId;
        } else { // 公式类型需要修改算子
            operatorInfoService.remove(new LambdaQueryWrapper<OperatorInfo>().eq(OperatorInfo::getName, para.getName()));

            OperatorInfo operatorInfo = new OperatorInfo();
            setOperatorPara(operatorInfo, para.getFormula(), para.getName(), para.getDataVariables());
            operatorInfoService.save(operatorInfo);

            originIndicator.setIndicatorOperatorId(operatorInfo.getId());
            return operatorInfo.getId();
        }
    }

    private void setOperatorPara(OperatorInfo operatorInfo, String formula, String name, List<Map<String, Object>> dataVariables) {
        operatorInfo.setName(name);
        operatorInfo.setType(OperatorType.CUSTOM);
        HashMap<String, Object> map = new HashMap<>();
        map.put("formula", formula);
        map.put("dataVariables", dataVariables);
        String s = JSONUtil.toJsonStr(map);
        operatorInfo.setData(s);
    }

    @Override
    public IndicatorInfoVo detailById(Integer id) {
        IndicatorInfo indicator = getById(id);
        if (indicator == null) {
            throw new EeServiceException("找不到该指标" + id);
        }

        //查询指标算子
        OperatorInfo oldOperator = indicator.getIndicatorOperatorId() == null
                ? null : operatorInfoService.getById(indicator.getIndicatorOperatorId());

        //转换Vo
        IndicatorInfoVo indicatorInfoVo = BeanUtil.copyProperties(indicator, IndicatorInfoVo.class);
        if (oldOperator != null) {
            OperatorInfoVo operatorInfoVo = BeanUtil.copyProperties(oldOperator, OperatorInfoVo.class);
            indicatorInfoVo.setIndicatorOperator(operatorInfoVo);
        }

        IndicatorInfo.DataBinding dataBinding = indicatorInfoVo.getDataBinding();
        if (dataBinding != null) {
            List<IndicatorInfo.DataBinding.Binding> bindings = dataBinding.getBindings();
            if (bindings != null && !bindings.isEmpty()) {
                for (IndicatorInfo.DataBinding.Binding binding : bindings) {
                    int dataItemId = binding.getDataItemId();
                    DataItemInfo dataItemInfo = dataItemInfoMapper.selectById(dataItemId);
                    binding.setName(dataItemInfo.getName());
                }
            }
        }

        return indicatorInfoVo;
    }

    @Override
    public IndicatorInfo addName(IndicatorInfoAddForm form) {
        //指标同名检查
        Integer count = lambdaQuery().eq(IndicatorInfo::getName, form.getName()).count();
        if (count > 0) {
            throw new EeServiceException("存在同名指标");
        }

        //新建指标
        IndicatorInfo indicatorInfo = new IndicatorInfo();
        BeanUtil.copyProperties(form, indicatorInfo);
        //设置为自定义类型
        indicatorInfo.setType(IndicatorInfoType.CUSTOM);
        indicatorInfo.setLevel(3);

        //保存指标信息
        boolean save = save(indicatorInfo);
        if (!save) {
            throw new EeServiceException("保存失败");
        }

        return indicatorInfo;
    }
}
