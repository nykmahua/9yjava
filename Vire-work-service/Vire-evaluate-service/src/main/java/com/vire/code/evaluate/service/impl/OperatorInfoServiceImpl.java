package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.consts.OperatorType;
import com.vire.code.evaluate.entity.vo.OperatorInfoVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.entity.form.OperatorInfoAddForm;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.mapper.OperatorInfoMapper;
import com.vire.code.evaluate.service.IOperatorInfoService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 算子信息 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class OperatorInfoServiceImpl extends ServiceImpl<OperatorInfoMapper, OperatorInfo> implements IOperatorInfoService {
    @Override
    public void addOperator(OperatorInfoAddForm para) {
        //TODO 具体算子的参数结构待定，没有新增算子的界面
        OperatorInfo info = new OperatorInfo();
        BeanUtil.copyProperties(para, info);
        save(info);
    }

    @Override
    public List<OperatorInfoVo> getAll(String key) {
        QueryWrapper<OperatorInfo> queryWrapper = new QueryWrapper<OperatorInfo>()
                .like(StringUtils.isNotBlank(key), "name", key);
        List<OperatorInfo> list = list(queryWrapper);
        return BeanUtil.copyToList(list, OperatorInfoVo.class);
    }

    @Override
    public boolean deleteOperatorById(Integer id) {
        OperatorInfo info = getById(id);
        if (info == null) {
            return true;
        }
        if (Objects.equals(info.getType(), OperatorType.BASIC)) {
            throw new EeServiceException("不能删除基础算子");
        }
        return removeById(id);
    }
}
