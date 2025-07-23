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
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.entity.vo.IndicatorInfoVo;
import com.vire.code.evaluate.entity.vo.OperatorInfoVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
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
    private ConfigValue configValue;

    @Autowired
    private IOperatorInfoService operatorInfoService;

    @Autowired
    private IIndicatorSystemService systemService;

    @Autowired
    private IIndicatorSystemNodeService nodeService;

    @Override
    public List<IndicatorInfoVo> getAll(String key) {
        LambdaQueryWrapper<IndicatorInfo> queryWrapper = new QueryWrapper<IndicatorInfo>()
                .lambda()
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
        //设置为自定义类型
        indicatorInfo.setType(IndicatorInfoType.CUSTOM);
        //三级指标需要自定义算子和基础算子
        if (form.getLevel() == IndicatorLevel.LEVEL3) {
            if (form.getDataVariables() == null || form.getDataVariables().size() == 0) {
                throw new EeServiceException("变量不能为空");
            }

            //变量名称校验
            OperatorUtil.validateVariableNames(form.getDataVariables());

            if (StringUtils.isEmpty(form.getFormula())) {
                throw new EeServiceException("公式不能为空");
            }
            //新建算子
            OperatorInfo operatorInfo = new OperatorInfo();
            setOperatorPara(operatorInfo, form.getFormula(), form.getName(), form.getDataVariables());
            boolean save = operatorInfoService.save(operatorInfo);
            if (!save) {
                throw new EeServiceException("保存失败");
            }
            //关联指标自定义算子
            indicatorInfo.setIndicatorOperatorId(operatorInfo.getId());
        } else {
            indicatorInfo.setDataProperties(null);
        }
        //保存指标信息
        boolean save = save(indicatorInfo);
        if (!save) {
            throw new EeServiceException("保存失败");
        }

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

        //查询指标算子
        OperatorInfo oldOperator = oldIndicator.getIndicatorOperatorId() == null
                ? null : operatorInfoService.getById(oldIndicator.getIndicatorOperatorId());

        //更新指标
        IndicatorInfo indicatorInfo = new IndicatorInfo();
        indicatorInfo.setId(oldIndicator.getId());
        indicatorInfo.setName(para.getName());
        indicatorInfo.setIndicatorType(para.getIndicatorType());
        indicatorInfo.setDescription(para.getDescription());
        indicatorInfo.setDataProperties(para.getDataProperties());
        updateById(indicatorInfo);

        //更新对应算子
        if (oldIndicator.getLevel() == IndicatorLevel.LEVEL3) {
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

        IndicatorInfo indicatorInfo = new IndicatorInfo();
        //三级指标需要自定义算子和基础算子（增加）
        if (para.getLevel() == IndicatorLevel.LEVEL3) {
            if (para.getDataVariables() == null || para.getDataVariables().size() == 0) {
                throw new EeServiceException("变量不能为空");
            }

            //变量名称校验
            OperatorUtil.validateVariableNames(para.getDataVariables());

            if (StringUtils.isEmpty(para.getFormula())) {
                throw new EeServiceException("公式不能为空");
            }
            //新建算子
            OperatorInfo operatorInfo = new OperatorInfo();
            setOperatorPara(operatorInfo, para.getFormula(), para.getName(), para.getDataVariables());

            //更新前删除掉上次的数据
            operatorInfoService.remove(new LambdaQueryWrapper<OperatorInfo>().eq(OperatorInfo::getName, operatorInfo.getName()));

            boolean save = operatorInfoService.save(operatorInfo);
            if (!save) {
                throw new EeServiceException("保存失败");
            }
            //关联指标自定义算子
            indicatorInfo.setIndicatorOperatorId(operatorInfo.getId());
        } else {
            indicatorInfo.setDataProperties(null);
        }


        //查询指标算子
        OperatorInfo oldOperator = oldIndicator.getIndicatorOperatorId() == null
                ? null : operatorInfoService.getById(oldIndicator.getIndicatorOperatorId());

        //更新指标

        indicatorInfo.setId(oldIndicator.getId());
        indicatorInfo.setName(para.getName());
        indicatorInfo.setIndicatorType(para.getIndicatorType());
        indicatorInfo.setDescription(para.getDescription());
        indicatorInfo.setDataProperties(para.getDataProperties());
        updateById(indicatorInfo);

        //更新对应算子
        if (oldIndicator.getLevel() == IndicatorLevel.LEVEL3) {
            OperatorInfo operatorInfo = new OperatorInfo();
            operatorInfo.setId(oldOperator == null ? null : oldOperator.getId());
            setOperatorPara(operatorInfo, para.getFormula(), oldIndicator.getName(), para.getDataVariables());
            operatorInfoService.updateById(operatorInfo);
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
    public IndicatorInfoVo detailById(Integer id) {        //查询指标
        IndicatorInfo oldIndicator = getById(id);
        if (oldIndicator == null) {
            throw new EeServiceException("找不到该指标" + id);
        }

        //查询指标算子
        OperatorInfo oldOperator = oldIndicator.getIndicatorOperatorId() == null
                ? null : operatorInfoService.getById(oldIndicator.getIndicatorOperatorId());


        //转换Vo
        IndicatorInfoVo indicatorInfoVo = BeanUtil.copyProperties(oldIndicator, IndicatorInfoVo.class);
        if (oldOperator != null) {
            OperatorInfoVo operatorInfoVo = BeanUtil.copyProperties(oldOperator, OperatorInfoVo.class);
            indicatorInfoVo.setIndicatorOperator(operatorInfoVo);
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
