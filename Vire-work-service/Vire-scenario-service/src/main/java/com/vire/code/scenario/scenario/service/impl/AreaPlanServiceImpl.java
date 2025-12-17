package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.model.AreaBoundaryPoint;
import com.vire.code.scenario.scenario.entity.model.AreaPlan;
import com.vire.code.scenario.scenario.mapper.AreaPlanMapper;
import com.vire.code.scenario.scenario.service.IAreaBoundaryPointService;
import com.vire.code.scenario.scenario.service.IAreaPlanService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.StrUtils;
import com.vire.code.scenario.scenario.utils.script.ScriptBlockUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 区域规划表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:06
 */
@Service
public class AreaPlanServiceImpl extends ServiceImpl<AreaPlanMapper, AreaPlan> implements IAreaPlanService {

    @Resource
    private IAreaBoundaryPointService areaBoundaryPointService;



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAreaPlan(String scenarioEditId, JsonNode addPara) {
        ScenarioCacheUtil.OpenScenarioInfo cacheInfo = ScenarioCacheUtil.getCacheInfoAndValidate(scenarioEditId);

        // 保存区域规划
        AreaPlan areaPlan = convertAreaPlan(addPara,cacheInfo.getScenarioId());
        save(areaPlan);

        // 保存方位角
        List<AreaBoundaryPoint> areaBoundaryPointList = convertAreaBoundaryPoint(addPara,cacheInfo.getScenarioId(),areaPlan.getId());
        areaBoundaryPointService.saveBatch(areaBoundaryPointList);

        // TODO 增加写入脚本
        ScriptBlockUtils.writeAreaPlanScript(areaPlan,areaBoundaryPointList,cacheInfo.getLocalPath());
    }

    @Override
    public JsonNode getGlobalAreaPlan(String scenarioEditId) {
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        List<AreaPlan> areaPlanList = selectAreaPlanByScenarioId(scenarioId);
        if (CollUtil.isEmpty(areaPlanList)) {
            return null;
        }

        return null;
    }

    private List<AreaBoundaryPoint> convertAreaBoundaryPoint(JsonNode addPara, Long scenarioId, Long areaPlanId) {
        List<AreaBoundaryPoint> result = new ArrayList<>();


        AreaBoundaryPoint areaBoundaryPoint;
        JsonNode pointJsonNode = addPara.get("pointLists");
        for (JsonNode node : pointJsonNode) {
            areaBoundaryPoint = new AreaBoundaryPoint();
            areaBoundaryPoint.setScenarioId(scenarioId);
            areaBoundaryPoint.setAreaPlanId(areaPlanId);
            result.add(areaBoundaryPoint);

            String longitude = node.get("longitude").asText();
            areaBoundaryPoint.setLongitude(new BigDecimal(longitude));

            String latitude = node.get("latitude").asText();
            areaBoundaryPoint.setLatitude(new BigDecimal(latitude));
        }
        return result;
    }

    private AreaPlan convertAreaPlan(JsonNode addPara, Long scenarioId) {
        AreaPlan areaPlan = new AreaPlan();
        areaPlan.setScenarioId(scenarioId);
        String zoneName = addPara.get("zoneName").asText();
        areaPlan.setAreaName(zoneName);

        String zoneType = addPara.get("zoneType").asText();
        areaPlan.setAreaType(zoneType);

        String minimumAltitude = addPara.get("minimum_altitude").asText();
        if (StrUtils.isNotBlank(minimumAltitude)) {
            String[] split = StrUtils.splitValidate(minimumAltitude, " ", 2);
            areaPlan.setMinAltitude(new BigDecimal(split[0]));
            areaPlan.setMinAltitudeUnit(split[1]);
        }

        String maximumAltitude = addPara.get("maximum_altitude").asText();
        if (StrUtils.isNotBlank(maximumAltitude)) {
            String[] split = StrUtils.splitValidate(maximumAltitude, " ", 2);
            areaPlan.setMaxAltitude(new BigDecimal(split[0]));
            areaPlan.setMaxAltitudeUnit(split[1]);
        }


        String heading = addPara.get("heading").asText();
        if (StrUtils.isNotBlank(heading)) {
            String[] split = StrUtils.splitValidate(heading, " ", 2);
            areaPlan.setAzimuth(new BigDecimal(split[0]));
            areaPlan.setAzimuthUnit(split[1]);
        }

        String fillColor = addPara.get("fill_color").asText();
        areaPlan.setFillColor(fillColor);

        String lineColor = addPara.get("line_color").asText();
        areaPlan.setBoundaryColor(lineColor);
        return areaPlan;
    }

    private List<AreaPlan> selectAreaPlanByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<AreaPlan> queryWrapper = Wrappers.lambdaQuery(AreaPlan.class)
                .eq(AreaPlan::getScenarioId, scenarioId);
        return list(queryWrapper);
    }
}
