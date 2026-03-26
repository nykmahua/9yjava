package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.consts.OperatorType;
import com.vire.code.evaluate.entity.form.OperatorInfoModifyForm;
import com.vire.code.evaluate.entity.vo.OperatorInfoVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.entity.form.OperatorInfoAddForm;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.mapper.OperatorInfoMapper;
import com.vire.code.evaluate.service.IOperatorInfoService;
import com.vire.code.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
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
    public OperatorInfo addOperator(OperatorInfoAddForm para) {
        validateNameExist(para.getName(),null);
        OperatorInfo info = new OperatorInfo();
        BeanUtil.copyProperties(para, info);
        save(info);
        return info;
    }

    private void validateNameExist(String name, Integer id) {
        Wrappers.lambdaQuery(OperatorInfo.class)
                .eq(OperatorInfo::getName,name)
                .ne(ObjectUtil.isNotNull(id),OperatorInfo::getId,id);
    }

    @Override
    public void modifyOperator(int id, OperatorInfoModifyForm para) {
        OperatorInfo operatorInfo = baseMapper.selectById(id);
        if (Objects.isNull(operatorInfo)) {
            throw new ServiceException("算子不存在");
        }
        validateNameExist(para.getName(),id);
        BeanUtils.copyProperties(para, operatorInfo);
        operatorInfo.setId(id);
        updateById(operatorInfo);
    }

    @Override
    public List<OperatorInfoVo> getAll(String key) {
        QueryWrapper<OperatorInfo> queryWrapper = new QueryWrapper<OperatorInfo>()
                .like(StringUtils.isNotBlank(key), "name", key);
        List<OperatorInfo> list = list(queryWrapper);
        return BeanUtil.copyToList(list, OperatorInfoVo.class);
    }

    @Override
    public void deleteOperatorById(Integer id) {
        OperatorInfo info = getById(id);
        if (Objects.equals(info.getType(), OperatorType.BASIC)) {
            throw new ServiceException("不能删除基础算子");
        }
        removeById(id);
    }

}
