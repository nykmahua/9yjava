package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.UnitTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.UnitTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.UnitType;
import com.vire.code.scenario.module.entity.vo.UnitTypeVo;
import com.vire.code.scenario.module.mapper.UnitTypeMapper;
import com.vire.code.scenario.module.service.IUnitTypeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UnitTypeServiceImpl extends ServiceImpl<UnitTypeMapper, UnitType>
        implements IUnitTypeService {

    @Override
    public List<UnitTypeVo> getList(String keyword) {
        LambdaQueryWrapper<UnitType> query = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            query.like(UnitType::getName, keyword).or()
                    .like(UnitType::getDisplayName, keyword);
        }
        return baseMapper.selectList(query).stream().map(aUnitType -> {
            UnitTypeVo unitTypeVo = new UnitTypeVo();
            BeanUtils.copyProperties(aUnitType, unitTypeVo);
            return unitTypeVo;
        }).collect(Collectors.toList());
    }

    @Override
    public long create(UnitTypeCreateRequest request) {
        UnitType UnitType = new UnitType();
        BeanUtils.copyProperties(request, UnitType);

        baseMapper.insert(UnitType);

        return UnitType.getId();
    }

    @Override
    public void modify(long id, UnitTypeModifyRequest request) {
        UnitType UnitType = baseMapper.selectById(id);
        if (UnitType == null) {
            throw new ServiceException("单位类型不存在");
        }
        BeanUtils.copyProperties(request, UnitType);
        UnitType.setId(id);
        baseMapper.updateById(UnitType);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




