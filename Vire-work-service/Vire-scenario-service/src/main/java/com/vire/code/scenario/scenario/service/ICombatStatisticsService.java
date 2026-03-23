package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.dto.CombatVO;
import com.vire.code.scenario.scenario.entity.dto.CombatStatisticsReqDTO;

import java.util.List;

public interface ICombatStatisticsService {

    List<CombatVO> getCombats(CombatStatisticsReqDTO reqDTO);
}
