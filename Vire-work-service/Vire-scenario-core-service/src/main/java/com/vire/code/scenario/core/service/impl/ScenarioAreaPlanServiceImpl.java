package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.aspect.ScenarioSync;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioZoneAddGridForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioAreaPlanMapper;
import com.vire.code.scenario.core.service.IScenarioAreaBoundaryPointService;
import com.vire.code.scenario.core.service.IScenarioAreaPlanService;
import com.vire.code.scenario.core.utils.EarthPositionCalculateUtil;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils;
import javafx.geometry.Point3D;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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
public class ScenarioAreaPlanServiceImpl extends ServiceImpl<ScenarioAreaPlanMapper, ScenarioAreaPlan> implements IScenarioAreaPlanService {

    @Resource
    private IScenarioAreaBoundaryPointService areaBoundaryPointService;

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @ScenarioSync
    public void saveAreaPlan(ScenarioAreaPlanAddForm areaPlanAddForm) {
        // 保存区域规划
        ScenarioAreaPlan areaPlan = convertAreaPlan(areaPlanAddForm);
        save(areaPlan);

        // 保存方位角
        List<ScenarioAreaBoundaryPoint> areaBoundaryPointList = convertAreaBoundaryPoint(areaPlanAddForm,areaPlan.getId());
        areaBoundaryPointService.saveBatch(areaBoundaryPointList);
    }

    @Override
    public List<ScenarioAreaPlanVO> getGlobalAreaPlan(Long scenarioId) {
        List<ScenarioAreaPlan> areaPlanList = selectListByScenarioId(scenarioId);
        if (CollUtil.isEmpty(areaPlanList)) {
            return null;
        }

        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAreaPlanGrid(ScenarioZoneAddGridForm zoneAddGridForm) {
        doSaveAreaPlanGrid(zoneAddGridForm);
    }

    @Override
    public List<ScenarioAreaPlan> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioAreaPlan> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        return list(queryWrapper);
    }

    private void doSaveAreaPlanGrid(ScenarioZoneAddGridForm zoneAddGridForm) {
        // 单位m
        Double cellLength = zoneAddGridForm.getCellLength();
        // 左上角顶点的坐标
        ScenarioZoneAddGridForm.Point leftPoint = zoneAddGridForm.getLeftPoint();
        Double longitude = leftPoint.getLongitude();
        Double latitude = leftPoint.getLatitude();
        Integer xCount = zoneAddGridForm.getXaxisCount();
        Integer yCount = zoneAddGridForm.getYaxisCount();

        ScenarioAreaPlan areaPlan = new ScenarioAreaPlan();
        areaPlan.setScenarioId(zoneAddGridForm.getScenarioId());
        areaPlan.setAreaName(zoneAddGridForm.getZoneNamePrefix());
        areaPlan.setAreaType("polygon"); // TODO 区域类型
        areaPlan.setLeftLongitude(new BigDecimal(longitude));
        areaPlan.setLeftLatitude(new BigDecimal(latitude));
        areaPlan.setGridLength(new BigDecimal(zoneAddGridForm.getCellLength()));
        areaPlan.setCrosswise(xCount);
        areaPlan.setLengthways(yCount);

        if (StrUtils.isNotBlank(zoneAddGridForm.getMinimum_altitude())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getMinimum_altitude(), CommConstants.BLANK_SPACE, 2);
            areaPlan.setMinAltitude(new BigDecimal(split[0]));
            areaPlan.setMinAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(zoneAddGridForm.getMaximum_altitude())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getMaximum_altitude(), CommConstants.BLANK_SPACE, 2);
            areaPlan.setMaxAltitude(new BigDecimal(split[0]));
            areaPlan.setMaxAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(zoneAddGridForm.getHeading())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getHeading(), CommConstants.BLANK_SPACE, 2);
            areaPlan.setAzimuth(new BigDecimal(split[0]));
            areaPlan.setAzimuthUnit(split[1]);
        }
        areaPlan.setFillColor(zoneAddGridForm.getFill_color());
        areaPlan.setBoundaryColor(zoneAddGridForm.getLine_color());
        save(areaPlan);
//
//        // 计算出来的区域数
//        return EarthPositionCalculateUtil.pointListByGrid(longitude, latitude, cellLength, xCount, yCount);
    }

    private List<ScenarioAreaBoundaryPoint> convertAreaBoundaryPoint(ScenarioAreaPlanAddForm areaPlanAddForm, Long areaPlanId) {
        List<ScenarioAreaBoundaryPoint> result = new ArrayList<>();
        ScenarioAreaBoundaryPoint areaBoundaryPoint;
        List<ScenarioAreaPlanAddForm.Point> pointLists = areaPlanAddForm.getPointLists();
        for (ScenarioAreaPlanAddForm.Point point : pointLists) {
            areaBoundaryPoint = new ScenarioAreaBoundaryPoint();
            areaBoundaryPoint.setScenarioId(areaPlanAddForm.getScenarioId());
            areaBoundaryPoint.setAreaPlanId(areaPlanId);
            result.add(areaBoundaryPoint);

            String longitude = point.getLongitude();
            String latitude = point.getLatitude();
            areaBoundaryPoint.setLongitude(new BigDecimal(longitude));
            areaBoundaryPoint.setLatitude(new BigDecimal(latitude));
        }
        return result;
    }

    private ScenarioAreaPlan convertAreaPlan(ScenarioAreaPlanAddForm areaPlanAddForm) {
        ScenarioAreaPlan areaPlan = new ScenarioAreaPlan();
        areaPlan.setScenarioId(areaPlanAddForm.getScenarioId());
        String zoneName = areaPlanAddForm.getZoneName();
        areaPlan.setAreaName(zoneName);

        String zoneType = areaPlanAddForm.getZoneType();
        areaPlan.setAreaType(zoneType);

        // 中心经度
        String centerLongitude = areaPlanAddForm.getPositionLon();
        areaPlan.setCenterLongitude(new BigDecimal(centerLongitude));

        // 中心纬度
        String centerLatitude = areaPlanAddForm.getPositionLat();
        areaPlan.setCenterLatitude(new BigDecimal(centerLatitude));

        // 最小半径
        String minimumRadius = areaPlanAddForm.getMinimumRadius();
        if (StrUtils.isNotBlank(minimumRadius)) {
            String[] split = StrUtils.splitValidate(minimumRadius, CommConstants.BLANK_SPACE, 2);
            areaPlan.setMinimumRadius(new BigDecimal(split[0]));
            areaPlan.setMinimumRadiusUnit(split[1]);
        }

        // 最大半径
        String maximumRadius = areaPlanAddForm.getMaximumRadius();
        if (StrUtils.isNotBlank(maximumRadius)) {
            String[] split = StrUtils.splitValidate(maximumRadius, CommConstants.BLANK_SPACE, 2);
            areaPlan.setMaximumRadius(new BigDecimal(split[0]));
            areaPlan.setMaximumRadiusUnit(split[1]);
        }


        // 起始角度
        String startAngle = areaPlanAddForm.getStartAngle();
        if (StrUtils.isNotBlank(startAngle)) {
            String[] split = StrUtils.splitValidate(startAngle, CommConstants.BLANK_SPACE, 2);
            areaPlan.setStartAngle(new BigDecimal(split[0]));
            areaPlan.setStartAngleUnit(split[1]);
        }

        // 终止角度
        String endAngle = areaPlanAddForm.getStopAngle();
        if (StrUtils.isNotBlank(endAngle)) {
            String[] split = StrUtils.splitValidate(endAngle, CommConstants.BLANK_SPACE, 2);
            areaPlan.setEndAngle(new BigDecimal(split[0]));
            areaPlan.setEndAngleUnit(split[1]);
        }

        // 横轴长度
        String horizontalLength = areaPlanAddForm.getLateralAxis();
        if (StrUtils.isNotBlank(horizontalLength)) {
            String[] split = StrUtils.splitValidate(horizontalLength, CommConstants.BLANK_SPACE, 2);
            areaPlan.setHorizontalLength(new BigDecimal(split[0]));
            areaPlan.setHorizontalLengthUnit(split[1]);
        }


        // 纵轴长度
        String verticalLength = areaPlanAddForm.getLongitudinalAxis();
        if (StrUtils.isNotBlank(verticalLength)) {
            String[] split = StrUtils.splitValidate(verticalLength, CommConstants.BLANK_SPACE, 2);
            areaPlan.setVerticalLength(new BigDecimal(split[0]));
            areaPlan.setVerticalLengthUnit(split[1]);
        }

        String minimumAltitude = areaPlanAddForm.getMinimumAltitude();
        if (StrUtils.isNotBlank(minimumAltitude)) {
            String[] split = StrUtils.splitValidate(minimumAltitude, CommConstants.BLANK_SPACE, 2);
            areaPlan.setMinAltitude(new BigDecimal(split[0]));
            areaPlan.setMinAltitudeUnit(split[1]);
        }

        String maximumAltitude = areaPlanAddForm.getMaximumAltitude();
        if (StrUtils.isNotBlank(maximumAltitude)) {
            String[] split = StrUtils.splitValidate(maximumAltitude, CommConstants.BLANK_SPACE, 2);
            areaPlan.setMaxAltitude(new BigDecimal(split[0]));
            areaPlan.setMaxAltitudeUnit(split[1]);
        }


        String heading = areaPlanAddForm.getHeading();
        if (StrUtils.isNotBlank(heading)) {
            String[] split = StrUtils.splitValidate(heading, CommConstants.BLANK_SPACE, 2);
            areaPlan.setAzimuth(new BigDecimal(split[0]));
            areaPlan.setAzimuthUnit(split[1]);
        }

        String fillColor = areaPlanAddForm.getFillColor();
        areaPlan.setFillColor(fillColor);

        String lineColor = areaPlanAddForm.getLineColor();
        areaPlan.setBoundaryColor(lineColor);
        return areaPlan;
    }

    private LambdaQueryWrapper<ScenarioAreaPlan> buildLambdaQueryWrapper(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioAreaPlan.class)
                .eq(ScenarioAreaPlan::getScenarioId, scenarioId)
                .eq(ScenarioAreaPlan::getVersionId,versionId);
    }
}
