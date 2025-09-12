package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatType;
import com.vire.code.scenario.module.entity.model.PlatType;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import com.vire.code.scenario.module.service.IPlatTypeService;
import com.vire.code.scenario.module.mapper.PlatTypeMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlatTypeServiceImpl extends ServiceImpl<PlatTypeMapper, PlatType>
        implements IPlatTypeService {

    @Override
    public List<PlatTypeVo> getList(String keyword) {
        LambdaQueryWrapper<PlatType> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query.like(PlatType::getName, keyword);
        }

        List<PlatTypeVo> platTypes = baseMapper.selectList(query).stream().map(e -> {
            PlatTypeVo vo = new PlatTypeVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return platTypes;
    }

    @Override
    public PlatTypeVo get(Long id) {
        PlatType platType = baseMapper.selectById(id);
        PlatTypeVo platTypeVo = new PlatTypeVo();
        BeanUtils.copyProperties(platType, platTypeVo);
        return platTypeVo;
    }

    @Override
    public long create(PlatTypeCreateRequest request) {
        PlatType platType = new PlatType();
        BeanUtils.copyProperties(request, platType);
        baseMapper.insert(platType);
        return platType.getId();
    }

    @Override
    public void modify(Long id, PlatTypeModifyRequest request) {
        PlatType platType = baseMapper.selectById(id);
        if (platType == null) {
            throw new ServiceException("平台类型不存在");
        }

        PlatType newPlatType = new PlatType();
        BeanUtils.copyProperties(request, newPlatType);
        newPlatType.setId(id);

        baseMapper.updateById(newPlatType);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}




