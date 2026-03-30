/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.mapper.ScenarioMapper;
import com.vire.code.scenario.scenario.service.IScenarioViewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ScenarioViewServiceImpl implements IScenarioViewService {

    @Autowired
    private ScenarioMapper scenarioMapper;

    @Override
    public void increaseViewCount(Long scenarioId) {
        Scenario scenario = scenarioMapper.selectById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        scenarioMapper.increaseViewCount(scenario.getId());
    }

}
