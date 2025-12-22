package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.core.aspect.ScenarioSync;
import com.vire.code.scenario.core.entity.form.scenario.area.AreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ZoneAddGridForm;
import com.vire.code.scenario.core.entity.model.scenario.AreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.AreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.area.AreaPlanVO;
import com.vire.code.scenario.core.mapper.scenario.AreaPlanMapper;
import com.vire.code.scenario.core.service.IAreaBoundaryPointService;
import com.vire.code.scenario.core.service.IAreaPlanService;
import com.vire.code.scenario.core.utils.EarthPositionCalculateUtil;
import com.vire.code.scenario.core.utils.StrUtils;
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
public class AreaPlanServiceImpl extends ServiceImpl<AreaPlanMapper, AreaPlan> implements IAreaPlanService {

    @Resource
    private IAreaBoundaryPointService areaBoundaryPointService;



    @Override
    @Transactional(rollbackFor = Exception.class)
    @ScenarioSync
    public void saveAreaPlan(AreaPlanAddForm areaPlanAddForm) {
        // 保存区域规划
        AreaPlan areaPlan = convertAreaPlan(areaPlanAddForm);
        save(areaPlan);

        // 保存方位角
        List<AreaBoundaryPoint> areaBoundaryPointList = convertAreaBoundaryPoint(areaPlanAddForm,areaPlan.getId());
        areaBoundaryPointService.saveBatch(areaBoundaryPointList);

        ScriptBlockUtils.writeAreaPlanScript(areaPlan,areaBoundaryPointList,areaPlanAddForm.getLocalPath());
    }

    @Override
    public List<AreaPlanVO> getGlobalAreaPlan(Long scenarioId) {
        List<AreaPlan> areaPlanList = selectListByScenarioId(scenarioId);
        if (CollUtil.isEmpty(areaPlanList)) {
            return null;
        }

        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAreaPlanGrid(ZoneAddGridForm zoneAddGridForm) {

        List<List<Point3D>> lists = doSaveAreaPlanGrid(zoneAddGridForm);
        ScriptBlockUtils.writeAreaPlanGridScript(zoneAddGridForm,lists);
    }

    @Override
    public List<AreaPlan> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<AreaPlan> queryWrapper = Wrappers.lambdaQuery(AreaPlan.class)
                .eq(AreaPlan::getScenarioId, scenarioId);
        return list(queryWrapper);
    }

    private List<List<Point3D>> doSaveAreaPlanGrid(ZoneAddGridForm zoneAddGridForm) {
        // 单位m
        Double cellLength = zoneAddGridForm.getCellLength();
        // 左上角顶点的坐标
        ZoneAddGridForm.Point leftPoint = zoneAddGridForm.getLeftPoint();
        Double longitude = leftPoint.getLongitude();
        Double latitude = leftPoint.getLatitude();
        Integer xCount = zoneAddGridForm.getXaxisCount();
        Integer yCount = zoneAddGridForm.getYaxisCount();

        AreaPlan areaPlan = new AreaPlan();
        areaPlan.setScenarioId(zoneAddGridForm.getScenarioId());
        areaPlan.setAreaName(zoneAddGridForm.getZoneNamePrefix());
        areaPlan.setAreaType("polygon"); // TODO 区域类型
        areaPlan.setLeftLongitude(new BigDecimal(longitude));
        areaPlan.setLeftLatitude(new BigDecimal(latitude));
        areaPlan.setGridLength(new BigDecimal(zoneAddGridForm.getCellLength()));
        areaPlan.setCrosswise(xCount);
        areaPlan.setLengthways(yCount);

        if (StrUtils.isNotBlank(zoneAddGridForm.getMinimum_altitude())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getMinimum_altitude(), " ", 2);
            areaPlan.setMinAltitude(new BigDecimal(split[0]));
            areaPlan.setMinAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(zoneAddGridForm.getMaximum_altitude())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getMaximum_altitude(), " ", 2);
            areaPlan.setMaxAltitude(new BigDecimal(split[0]));
            areaPlan.setMaxAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(zoneAddGridForm.getHeading())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getHeading(), " ", 2);
            areaPlan.setAzimuth(new BigDecimal(split[0]));
            areaPlan.setAzimuthUnit(split[1]);
        }
        areaPlan.setFillColor(zoneAddGridForm.getFill_color());
        areaPlan.setBoundaryColor(zoneAddGridForm.getLine_color());
        save(areaPlan);

        // 计算出来的区域数
        return EarthPositionCalculateUtil.pointListByGrid(longitude, latitude, cellLength, xCount, yCount);
    }

    private List<AreaBoundaryPoint> convertAreaBoundaryPoint(AreaPlanAddForm areaPlanAddForm, Long areaPlanId) {
        List<AreaBoundaryPoint> result = new ArrayList<>();


        AreaBoundaryPoint areaBoundaryPoint;
        List<AreaPlanAddForm.Point> pointLists = areaPlanAddForm.getPointLists();
        for (AreaPlanAddForm.Point point : pointLists) {
            areaBoundaryPoint = new AreaBoundaryPoint();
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

    private AreaPlan convertAreaPlan(AreaPlanAddForm areaPlanAddForm) {
        AreaPlan areaPlan = new AreaPlan();
        areaPlan.setScenarioId(areaPlanAddForm.getScenarioId());
        String zoneName = areaPlanAddForm.getZoneName();
        areaPlan.setAreaName(zoneName);

        String zoneType = areaPlanAddForm.getZoneType();
        areaPlan.setAreaType(zoneType);

        // 中心经度
        String centerLongitude = areaPlanAddForm.getPosition_lon();
        areaPlan.setCenterLongitude(new BigDecimal(centerLongitude));

        // 中心纬度
        String centerLatitude = areaPlanAddForm.getPosition_lat();
        areaPlan.setCenterLatitude(new BigDecimal(centerLatitude));

        // 最小半径
        String minimumRadius = areaPlanAddForm.getMinimum_radius();
        if (StrUtils.isNotBlank(minimumRadius)) {
            String[] split = StrUtils.splitValidate(minimumRadius, " ", 2);
            areaPlan.setMinimumRadius(new BigDecimal(split[0]));
            areaPlan.setMinimumRadiusUnit(split[1]);
        }

        // 最大半径
        String maximumRadius = areaPlanAddForm.getMaximum_radius();
        if (StrUtils.isNotBlank(maximumRadius)) {
            String[] split = StrUtils.splitValidate(maximumRadius, " ", 2);
            areaPlan.setMaximumRadius(new BigDecimal(split[0]));
            areaPlan.setMaximumRadiusUnit(split[1]);
        }


        // 起始角度
        String startAngle = areaPlanAddForm.getStart_angle();
        if (StrUtils.isNotBlank(startAngle)) {
            String[] split = StrUtils.splitValidate(startAngle, " ", 2);
            areaPlan.setStartAngle(new BigDecimal(split[0]));
            areaPlan.setStartAngleUnit(split[1]);
        }

        // 终止角度
        String endAngle = areaPlanAddForm.getStop_angle();
        if (StrUtils.isNotBlank(endAngle)) {
            String[] split = StrUtils.splitValidate(endAngle, " ", 2);
            areaPlan.setEndAngle(new BigDecimal(split[0]));
            areaPlan.setEndAngleUnit(split[1]);
        }

        // 横轴长度
        String horizontalLength = areaPlanAddForm.getLateral_axis();
        if (StrUtils.isNotBlank(horizontalLength)) {
            String[] split = StrUtils.splitValidate(horizontalLength, " ", 2);
            areaPlan.setHorizontalLength(new BigDecimal(split[0]));
            areaPlan.setHorizontalLengthUnit(split[1]);
        }


        // 纵轴长度
        String verticalLength = areaPlanAddForm.getLongitudinal_axis();
        if (StrUtils.isNotBlank(verticalLength)) {
            String[] split = StrUtils.splitValidate(verticalLength, " ", 2);
            areaPlan.setVerticalLength(new BigDecimal(split[0]));
            areaPlan.setVerticalLengthUnit(split[1]);
        }

        String minimumAltitude = areaPlanAddForm.getMinimum_altitude();
        if (StrUtils.isNotBlank(minimumAltitude)) {
            String[] split = StrUtils.splitValidate(minimumAltitude, " ", 2);
            areaPlan.setMinAltitude(new BigDecimal(split[0]));
            areaPlan.setMinAltitudeUnit(split[1]);
        }

        String maximumAltitude = areaPlanAddForm.getMaximum_altitude();
        if (StrUtils.isNotBlank(maximumAltitude)) {
            String[] split = StrUtils.splitValidate(maximumAltitude, " ", 2);
            areaPlan.setMaxAltitude(new BigDecimal(split[0]));
            areaPlan.setMaxAltitudeUnit(split[1]);
        }


        String heading = areaPlanAddForm.getHeading();
        if (StrUtils.isNotBlank(heading)) {
            String[] split = StrUtils.splitValidate(heading, " ", 2);
            areaPlan.setAzimuth(new BigDecimal(split[0]));
            areaPlan.setAzimuthUnit(split[1]);
        }

        String fillColor = areaPlanAddForm.getFill_color();
        areaPlan.setFillColor(fillColor);

        String lineColor = areaPlanAddForm.getLine_color();
        areaPlan.setBoundaryColor(lineColor);
        return areaPlan;
    }
}
