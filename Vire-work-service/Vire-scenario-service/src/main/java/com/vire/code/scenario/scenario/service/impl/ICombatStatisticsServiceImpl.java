package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.scenario.scenario.entity.dto.CombatStatisticsReqDTO;
import com.vire.code.scenario.scenario.entity.dto.CombatVO;
import com.vire.code.scenario.scenario.service.ICombatStatisticsService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ICombatStatisticsServiceImpl implements ICombatStatisticsService {

    @Resource
    private IReplayRecordService replayRecordService;


    @Override
    public List<CombatVO> getCombats(CombatStatisticsReqDTO reqDTO) {
        List<CombatVO> combatVoList = new ArrayList<>();

        InputStream is;
        try {
            is = replayRecordService.downloadEvtFile(Long.parseLong(reqDTO.getRecordId()),reqDTO.getEvtName());
        } catch (Exception e) {
            log.info("获取evt文件失败，", e);
            return new ArrayList<>();
        }

        List<ReviewReportGenerator.Combat> combats = ReviewReportGenerator.generateCombatsData(is);
        for (ReviewReportGenerator.Combat combat : combats) {
            CombatVO combatVo = new CombatVO();
            combatVo.setStartTime(String.valueOf(combat.getStartTimeSecs()));
            combatVo.setEndTime(combat.getEndTimeSecs() == null ? "" : String.valueOf(combat.getEndTimeSecs()));
            combatVo.setAttacker(combat.getAttacker());
            combatVo.setIntendedTarget(combat.getIntendedTarget());
            combatVo.setTarget(combat.getTarget());
            combatVo.setWeapon(combat.getWeapon());
            combatVo.setTrackId(combat.getTrackId());
            combatVo.setInaccurateDistance(combat.getMissDistance() == null ? "" : String.valueOf(combat.getMissDistance()));
            combatVo.setResult(combat.getResult());
            combatVo.setExtResult(combat.getExtResult());
            combatVoList.add(combatVo);
        }

        return combatVoList;
    }

}
