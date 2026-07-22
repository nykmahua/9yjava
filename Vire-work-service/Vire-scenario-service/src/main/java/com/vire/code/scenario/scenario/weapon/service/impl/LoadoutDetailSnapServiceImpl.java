package com.vire.code.scenario.scenario.weapon.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetail;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetailSnap;
import com.vire.code.scenario.scenario.weapon.mapper.LoadoutDetailMapper;
import com.vire.code.scenario.scenario.weapon.mapper.LoadoutDetailSnapMapper;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutDetailSnapService;
import org.springframework.stereotype.Service;

@Service
public class LoadoutDetailSnapServiceImpl extends ServiceImpl<LoadoutDetailSnapMapper, LoadoutDetailSnap> implements ILoadoutDetailSnapService {
}
