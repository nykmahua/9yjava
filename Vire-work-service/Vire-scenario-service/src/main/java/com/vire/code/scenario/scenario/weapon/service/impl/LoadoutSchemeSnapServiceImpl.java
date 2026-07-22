package com.vire.code.scenario.scenario.weapon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.module.entity.form.PlatformAddComponentReq;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetailSnap;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutSchemeSnap;
import com.vire.code.scenario.scenario.weapon.mapper.LoadoutDetailSnapMapper;
import com.vire.code.scenario.scenario.weapon.mapper.LoadoutSchemeSnapMapper;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutSchemeSnapService;
import org.springframework.stereotype.Service;

@Service
public class LoadoutSchemeSnapServiceImpl extends ServiceImpl<LoadoutSchemeSnapMapper, LoadoutSchemeSnap>  implements  ILoadoutSchemeSnapService {

//    @Override
//    public void updateDetailByScheme(PlatformAddComponentReq req) {
//        String platformName = req.getPlatformName();
//        Long libraryId = req.getLibraryId();
//
//        LambdaQueryWrapper<LoadoutSchemeSnap> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(LoadoutSchemeSnap::get)
//        this.getOne()
//    }
}
