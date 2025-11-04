package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.utils.MinioUtil;
import com.vire.code.scenario.scenario.entity.dto.CombatStatisticsDTO;
import com.vire.code.scenario.scenario.entity.dto.CombatStatisticsReqDTO;
import com.vire.code.scenario.scenario.entity.dto.ReplayFileInfoDto;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.mapper.ReplayRecordMapper;
import com.vire.code.scenario.scenario.service.ICombatStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ICombatStatisticsServiceImpl implements ICombatStatisticsService {

    @Autowired
    private ReplayRecordMapper replayRecordMapper;

    @Override
    public List<CombatStatisticsDTO> parseEvt(CombatStatisticsReqDTO reqDTO) {
        List<CombatStatisticsDTO> list = new ArrayList<>();

        Map<String, List<String>> map = parseData(reqDTO);
        if (map == null) {
            return null;
        }
        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            List<String> value = entry.getValue();
            String[] value1 = value.get(0).split(" "), value2 = value.get(1).split(" "), value3 = value.get(2).split(" "),
                    value5 = value.get(4).split(" "), value6 = value.get(5).split(" ");

            CombatStatisticsDTO dto = new CombatStatisticsDTO();
            dto.setStartTime(value1[0]);
            dto.setEndTime(value3[0]);
            dto.setAttacker(value1[2]);
            dto.setTarget(value1[3]);
            dto.setIntendedTarget(value1[3]);
            dto.setWeapon(value1[4]);
            dto.setTrackId(value.get(3));
            dto.setInaccurateDistance(value6[2]);

            // 命中目标 空中引爆，未击中任何目标
            String str = value2[1];
            if (str.contains("HIT")) {
                dto.setResult("命中目标");
            } else {
                dto.setResult("空中引爆，未击中任何目标");
            }
            dto.setExtResult(value5[2]);
            list.add(dto);
        }
        return list;
    }


    private Map<String, List<String>> parseData(CombatStatisticsReqDTO reqDTO) {
        // 按照列表格式返回数据
        Map<String, List<String>> map = new LinkedHashMap<>();
        try {

            ReplayRecord replayRecord = replayRecordMapper.selectOne(new LambdaQueryWrapper<ReplayRecord>()
                    .eq(ReplayRecord::getId, reqDTO.getRecordId())
                    .eq(ReplayRecord::getSourceId, reqDTO.getScenarioId()));

            List<ReplayFileInfoDto> replayFileInfoDtos = JSON.parseArray(replayRecord.getFileList(), ReplayFileInfoDto.class);

            Long evtFileId = null;
            for (ReplayFileInfoDto replayFileInfoDto : replayFileInfoDtos) {
                List<ReplayFileInfoDto.FileInfo> files = replayFileInfoDto.getFiles();
                for (ReplayFileInfoDto.FileInfo fileInfo : files) {
                    if (fileInfo.getFileName().contains(".evt")) {
                        evtFileId = fileInfo.getFileId();
                        break;
                    }
                }
            }

            if (evtFileId == null) {
                return map;
            }

            // 整合evt文件里的内容
            StringBuilder sb = new StringBuilder();
            // 下载文件
            File downloadFile = MinioUtil.downloadFile(evtFileId);
            BufferedReader br = new BufferedReader(new FileReader(downloadFile));
            String lineTemp;
            while ((lineTemp = br.readLine()) != null) {
                sb.append(lineTemp).append("\n");
            }
            String evtStr = sb.toString();

            List<String> firedList = new ArrayList<>();
            List<String> targetList = new ArrayList<>();

            String keyword = "WEAPON_FIRED";
            String targetType = "Target_Track";

            String terminated = "WEAPON_TERMINATED";
            for (String line : evtStr.split("\n")) {
                if (line.contains(keyword)) {
                    firedList.add(line);
                }
                if (line.contains(targetType)) {
                    targetList.add(line);
                }
            }

            List<String> combatList = new ArrayList<>();
            for (String fired : firedList) {
                String[] sp = fired.split(" ");
                combatList.add(sp[2] + " " + sp[3] + " " + sp[4]);
            }

            for (String combat : combatList) {
                List<String> hitAndMissList = new ArrayList<>();
                for (String line : evtStr.split("\n")) {
                    if (line.contains(combat)) {
                        hitAndMissList.add(line);
                    }
                }
                List<String> hitList = new ArrayList<>();
                for (String hitAndMiss : hitAndMissList) {
                    if (hitAndMiss.contains(combat)) {
                        hitList.add(hitAndMiss);
                    }
                }
                for (String target : targetList) {
                    String[] sp = target.split(" ");
                    hitList.add(sp[2]);
                    targetList.remove(0);
                    break;
                }
                String t = terminated + " " + combat;

                BufferedReader br1 = new BufferedReader(new FileReader(downloadFile));
                String line;
                boolean found = false;
                int count = 0;
                int count1 = 0;
                while ((line = br1.readLine()) != null) {
                    if (line.contains(t)) {
                        found = true;
                    }
                    if (found) {
                        if (count++ == 2) {
                            hitList.add(line);
                        }
                        if (count1++ == 7) {
                            hitList.add(line);
                            break;
                        }
                    }
                }
                map.put(combat, hitList);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return map;
    }

}
