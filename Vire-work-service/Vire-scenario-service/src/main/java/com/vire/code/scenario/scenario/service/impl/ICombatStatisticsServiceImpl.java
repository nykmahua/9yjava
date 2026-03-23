package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.scenario.scenario.entity.dto.CombatStatisticsReqDTO;
import com.vire.code.scenario.scenario.entity.dto.CombatVO;
import com.vire.code.scenario.scenario.service.ICombatStatisticsService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ICombatStatisticsServiceImpl implements ICombatStatisticsService {

    @Resource
    private IReplayRecordService replayRecordService;


    @Override
    public List<CombatVO> getCombats(CombatStatisticsReqDTO reqDTO) {
        List<CombatVO> combatVoList = new ArrayList<>();

        InputStream is = replayRecordService.downloadEvtFile(Long.parseLong(reqDTO.getRecordId()));
        List<ReviewReportGenerator.Combat> combats = ReviewReportGenerator.generateCombatsData(is);
        for (ReviewReportGenerator.Combat combat : combats) {
            CombatVO combatVo = new CombatVO();
            combatVo.setStartTime(String.valueOf(combat.getStartTimeSecs()));
            combatVo.setEndTime(String.valueOf(combat.getEndTimeSecs()));
            combatVo.setAttacker(combat.getAttacker());
            combatVo.setIntendedTarget(combat.getTarget());
            combatVo.setTarget(combat.getHitTarget());
            combatVo.setWeapon(combat.getWeapon());
            combatVo.setTrackId(combat.getTrackId());
            combatVo.setInaccurateDistance(String.valueOf(combat.getMissDistance()));
            combatVo.setResult(combat.getResult());
            combatVo.setExtResult(combat.getExtResult());
            combatVoList.add(combatVo);
        }

        return combatVoList;
    }

}
