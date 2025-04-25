package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.mapper.EvtResourceMapper;
import com.vire.code.scenario.scenario.service.IEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EventServiceImpl extends ServiceImpl<EvtResourceMapper,EvtResource> implements IEventService {


}
