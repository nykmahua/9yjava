package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.dto.CombatStatisticsDTO;
import com.vire.code.scenario.scenario.entity.dto.CombatStatisticsReqDTO;
import com.vire.code.scenario.scenario.service.ICombatStatisticsService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Api(tags = "交战统计", value = "交战统计")
@RequestMapping("/combat-statistics")
public class CombatStatisticsController {


    @Autowired
    private ICombatStatisticsService iCombatStatisticsService;

    @PostMapping("/parseEvt")
    private Result<List<CombatStatisticsDTO>> parseEvt(@RequestBody CombatStatisticsReqDTO reqDTO) {
        List<CombatStatisticsDTO> combatStatisticsDTOS = null;
        try {
            combatStatisticsDTOS = iCombatStatisticsService.parseEvt(reqDTO);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(combatStatisticsDTOS);
    }





}
