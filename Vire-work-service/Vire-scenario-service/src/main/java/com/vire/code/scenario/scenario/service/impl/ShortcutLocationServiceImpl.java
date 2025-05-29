package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.dto.ShortcutLocationDTO;
import com.vire.code.scenario.scenario.entity.model.ShortcutLocation;
import com.vire.code.scenario.scenario.mapper.ShortcutLocationMapper;
import com.vire.code.scenario.scenario.service.IShortcutLocationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ShortcutLocationServiceImpl implements IShortcutLocationService {

    @Autowired
    private ShortcutLocationMapper shortcutLocationMapper;

    @Override
    public Long save(ShortcutLocationDTO dto) {

        if (shortcutLocationMapper.selectCount(new LambdaQueryWrapper<ShortcutLocation>()
                .eq(ShortcutLocation::getName, dto.getName())) > 0) {
            throw new ServiceException("名称重复，请修改");
        }

        if (shortcutLocationMapper.selectCount(new LambdaQueryWrapper<ShortcutLocation>()
                .eq(ShortcutLocation::getShortcutKey, dto.getShortcutKey())) > 0) {
            throw new ServiceException("快捷键重复，请修改");
        }

        ShortcutLocation sl = new ShortcutLocation();
        BeanUtils.copyProperties(dto, sl);
        Long locationId = System.currentTimeMillis();
        sl.setLocationId(locationId);
        shortcutLocationMapper.insert(sl);
        return sl.getLocationId();
    }

    @Override
    public void update(ShortcutLocationDTO dto) {

        if (shortcutLocationMapper.selectCount(new LambdaQueryWrapper<ShortcutLocation>()
                .ne(ShortcutLocation::getLocationId, dto.getId())
                .eq(ShortcutLocation::getName, dto.getName())) > 0) {
            throw new ServiceException("名称重复，请修改");
        }

        if (shortcutLocationMapper.selectCount(new LambdaQueryWrapper<ShortcutLocation>()
                .ne(ShortcutLocation::getLocationId, dto.getId())
                .eq(ShortcutLocation::getShortcutKey, dto.getShortcutKey())) > 0) {
            throw new ServiceException("快捷键重复，请修改");
        }

        ShortcutLocation sl = new ShortcutLocation();
        BeanUtils.copyProperties(dto, sl);
        shortcutLocationMapper.update(sl, new LambdaQueryWrapper<ShortcutLocation>()
                .eq(ShortcutLocation::getLocationId, dto.getId()));
    }

    @Override
    public void delete(Long id) {
        shortcutLocationMapper.delete(new LambdaQueryWrapper<ShortcutLocation>()
                .eq(ShortcutLocation::getLocationId, id));
    }

    @Override
    public List<ShortcutLocationDTO> list() {
        List<ShortcutLocationDTO> dtos = new ArrayList<>();
        List<ShortcutLocation> list = shortcutLocationMapper.selectList(new LambdaQueryWrapper<>());
        for (ShortcutLocation sl : list) {
            ShortcutLocationDTO dto = new ShortcutLocationDTO();
            BeanUtils.copyProperties(sl, dto);
            dtos.add(dto);
        }
        return dtos;
    }

}
