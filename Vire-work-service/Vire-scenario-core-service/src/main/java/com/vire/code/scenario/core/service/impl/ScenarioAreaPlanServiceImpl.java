package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.Point3D;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.area.*;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.Point;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;
import com.vire.code.base.enums.AreaPlanTypeEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioAreaPlanMapper;
import com.vire.code.scenario.core.service.IScenarioAreaBoundaryPointService;
import com.vire.code.scenario.core.service.IScenarioAreaPlanService;
import com.vire.code.base.utils.EarthPositionCalculateUtil;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public void saveAreaPlan(ScenarioAreaPlanAddForm areaPlanAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(areaPlanAddForm.getScenarioId());
        // 保存区域规划
        ScenarioAreaPlan areaPlan = convertAreaPlan(areaPlanAddForm);
        areaPlan.setVersionId(versionId);
        save(areaPlan);

        // 保存方位角
        List<ScenarioAreaBoundaryPoint> areaBoundaryPointList = convertAreaBoundaryPoint(areaPlanAddForm.getPointLists(),areaPlanAddForm.getScenarioId(),areaPlan.getId(),versionId);
        if (CollUtil.isNotEmpty(areaBoundaryPointList)) {
            areaBoundaryPointService.saveBatch(areaBoundaryPointList);
        }
    }

    private void initDefault(ScenarioAreaPlan areaPlan) {
        // 椭圆 或 圆柱体
        if (AreaPlanTypeEnum.CYLINDROID.getCode().equals(areaPlan.getAreaType()) || AreaPlanTypeEnum.CYLINDER.getCode().equals(areaPlan.getAreaType())) {
            if (ObjectUtil.isNull(areaPlan.getStartAngle())) {
                areaPlan.setStartAngle(new BigDecimal("0"));
                areaPlan.setStartAngleUnit("degrees");
            }
            if (ObjectUtil.isNull(areaPlan.getEndAngle())) {
                areaPlan.setEndAngle(new BigDecimal("360"));
                areaPlan.setEndAngleUnit("degrees");
            }
        }
    }

    @Override
    public List<ScenarioAreaPlanVO> getGlobalAreaPlan(ScenarioAreaPlanSearchForm scenarioAreaPlanSearchForm) {
        List<ScenarioAreaPlan> areaPlanList = selectListByScenarioId(scenarioAreaPlanSearchForm.getScenarioId());
        Map<Long, List<ScenarioAreaBoundaryPoint>> areaBoundaryPointMap = areaBoundaryPointService.selectMapByScenarioId(scenarioAreaPlanSearchForm.getScenarioId());
        return convertScenarioAreaPlanVO(areaPlanList,areaBoundaryPointMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAreaPlanGrid(ScenarioAreaPlanAddGridForm zoneAddGridForm) {
        Long versionId = scenarioCache.getCurrentVersionId(zoneAddGridForm.getScenarioId());
        ScenarioAreaPlan scenarioAreaPlan = buildAreaPlanGrid(zoneAddGridForm, versionId);
        save(scenarioAreaPlan);
    }

    @Override
    public List<ScenarioAreaPlan> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioAreaPlan> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        return list(queryWrapper);
    }

    @Override
    public void delete(ScenarioAreaPlanDeleteForm areaPlanDeleteForm) {
        removeById(areaPlanDeleteForm.getId());
        areaBoundaryPointService.removeByAreaPlanId(areaPlanDeleteForm.getScenarioId(),areaPlanDeleteForm.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId) {
        List<ScenarioAreaPlan> scenarioAreaPlans = selectListByScenarioId(scenarioId);
        for (ScenarioAreaPlan scenarioAreaPlan : scenarioAreaPlans) {
            Long areaPlanId = scenarioAreaPlan.getId();
            scenarioAreaPlan.reset();
            scenarioAreaPlan.setScenarioId(newScenarioId);
            scenarioAreaPlan.setVersionId(versionId);
            save(scenarioAreaPlan);
            areaBoundaryPointService.copy(scenarioId,newScenarioId,versionId,areaPlanId,scenarioAreaPlan.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScenarioAreaPlanEditForm areaPlanEditForm) {
        Long versionId = scenarioCache.getCurrentVersionId(areaPlanEditForm.getScenarioId());
        validateExist(areaPlanEditForm.getId());
        ScenarioAreaPlan scenarioAreaPlan = BeanUtil.toBean(areaPlanEditForm, ScenarioAreaPlan.class);
        updateById(scenarioAreaPlan);

        List<ScenarioAreaBoundaryPoint> points = convertAreaBoundaryPoint(areaPlanEditForm.getPointLists(), areaPlanEditForm.getScenarioId(), scenarioAreaPlan.getId(),versionId);
        areaBoundaryPointService.update(points,scenarioAreaPlan.getScenarioId(),scenarioAreaPlan.getId());
    }

    @Override
    public List<ScenarioAreaBoundaryPoint> convertAreaBoundaryPoint(List<Point> pointLists,Long scenarioId, Long areaPlanId,Long versionId) {
        List<ScenarioAreaBoundaryPoint> result = new ArrayList<>();
        ScenarioAreaBoundaryPoint areaBoundaryPoint;
        if (CollUtil.isEmpty(pointLists)) {
            return result;
        }
        for (Point point : pointLists) {
            areaBoundaryPoint = new ScenarioAreaBoundaryPoint();
            areaBoundaryPoint.setScenarioId(scenarioId);
            areaBoundaryPoint.setAreaPlanId(areaPlanId);
            areaBoundaryPoint.setVersionId(versionId);
            result.add(areaBoundaryPoint);

            BigDecimal longitude = point.getLongitude();
            BigDecimal latitude = point.getLatitude();
            areaBoundaryPoint.setLongitude(longitude);
            areaBoundaryPoint.setLatitude(latitude);
        }
        return result;
    }

    @Override
    public ScenarioAreaPlan buildAreaPlanGrid(ScenarioAreaPlanAddGridForm zoneAddGridForm, Long versionId) {
        // 左上角顶点的坐标
        ScenarioAreaPlanAddGridForm.Point leftPoint = zoneAddGridForm.getLeftPoint();
        Double longitude = leftPoint.getLongitude();
        Double latitude = leftPoint.getLatitude();
        Integer xCount = zoneAddGridForm.getXaxisCount();
        Integer yCount = zoneAddGridForm.getYaxisCount();

        ScenarioAreaPlan areaPlan = new ScenarioAreaPlan();
        areaPlan.setScenarioId(zoneAddGridForm.getScenarioId());
        areaPlan.setAreaName(zoneAddGridForm.getZoneNamePrefix());
        areaPlan.setAreaType(AreaPlanTypeEnum.GRID.getCode());
        areaPlan.setLeftLongitude(new BigDecimal(longitude));
        areaPlan.setLeftLatitude(new BigDecimal(latitude));
        areaPlan.setGridLength(new BigDecimal(zoneAddGridForm.getCellLength()));
        areaPlan.setCrosswise(xCount);
        areaPlan.setLengthways(yCount);
        areaPlan.setVersionId(versionId);

        if (StrUtils.isNotBlank(zoneAddGridForm.getMinimumAltitude())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getMinimumAltitude(), CommConstants.BLANK_SPACE, 2);
            areaPlan.setMinAltitude(new BigDecimal(split[0]));
            areaPlan.setMinAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(zoneAddGridForm.getMaximumAltitude())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getMaximumAltitude(), CommConstants.BLANK_SPACE, 2);
            areaPlan.setMaxAltitude(new BigDecimal(split[0]));
            areaPlan.setMaxAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(zoneAddGridForm.getHeading())) {
            String[] split = StrUtils.splitValidate(zoneAddGridForm.getHeading(), CommConstants.BLANK_SPACE, 2);
            areaPlan.setAzimuth(new BigDecimal(split[0]));
            areaPlan.setAzimuthUnit(split[1]);
        }
        areaPlan.setFillColor(zoneAddGridForm.getFillColor());
        areaPlan.setBoundaryColor(zoneAddGridForm.getLineColor());
        return areaPlan;
    }

    @Override
    public List<ScenarioAreaPlanVO> convertScenarioAreaPlanVO(List<ScenarioAreaPlan> areaPlanList,Map<Long, List<ScenarioAreaBoundaryPoint>> areaBoundaryPointMap) {
        if (CollUtil.isEmpty(areaPlanList)) {
            return null;
        }
        List<ScenarioAreaPlanVO> result = new ArrayList<>();
        ScenarioAreaPlanVO areaPlanVO;
        ScenarioAreaPlanVO.Color color;
        for (int i = 0; i < areaPlanList.size(); i++) {
            ScenarioAreaPlan scenarioAreaPlan = areaPlanList.get(i);
            areaPlanVO = new ScenarioAreaPlanVO();


            areaPlanVO.setId(scenarioAreaPlan.getId());
            areaPlanVO.setZoneName(scenarioAreaPlan.getAreaName());
            areaPlanVO.setZoneType(scenarioAreaPlan.getAreaType());
            Point areaPlanPoint = new Point();
            areaPlanVO.setPosition(areaPlanPoint);

            if (ObjectUtil.isNotNull(scenarioAreaPlan.getMaxAltitude())) {
                areaPlanVO.setMaximum_altitude(NumberUtils.processDecimalScaleFive(scenarioAreaPlan.getMaxAltitude()) + CommConstants.BLANK_SPACE + scenarioAreaPlan.getMaxAltitudeUnit());
            }
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getMinAltitude())) {
                areaPlanVO.setMinimum_altitude(NumberUtils.processDecimalScaleFive(scenarioAreaPlan.getMinAltitude()) + CommConstants.BLANK_SPACE + scenarioAreaPlan.getMinAltitudeUnit());
            }
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getAzimuth())) {
                areaPlanVO.setHeading(NumberUtils.processDecimalScaleFive(scenarioAreaPlan.getAzimuth()) + CommConstants.BLANK_SPACE + scenarioAreaPlan.getAzimuthUnit());
            }
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getCenterLatitude())) {
                areaPlanPoint.setLatitude(NumberUtils.roundDecimals(scenarioAreaPlan.getCenterLatitude(),4));
                areaPlanVO.setPosition_lat(NumberUtils.roundDecimals(scenarioAreaPlan.getCenterLatitude(),4));
            }
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getCenterLongitude())) {
                areaPlanPoint.setLongitude(NumberUtils.roundDecimals(scenarioAreaPlan.getCenterLongitude(),4));
                areaPlanVO.setPosition_lon(NumberUtils.roundDecimals(scenarioAreaPlan.getCenterLongitude(),4));
            }
            // 横轴长度
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getHorizontalLength())) {
                areaPlanVO.setLateral_axis(NumberUtils.processDecimalScaleFive(scenarioAreaPlan.getHorizontalLength()) + CommConstants.BLANK_SPACE + scenarioAreaPlan.getHorizontalLengthUnit());
            }
            // 纵轴长度
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getVerticalLength())) {
                areaPlanVO.setLongitudinal_axis(NumberUtils.processDecimalScaleFive(scenarioAreaPlan.getVerticalLength()) + CommConstants.BLANK_SPACE + scenarioAreaPlan.getVerticalLengthUnit());
            }
            // 最大半径单位
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getMaximumRadius())) {
                areaPlanVO.setMaximum_radius(NumberUtils.processDecimalScaleFive(scenarioAreaPlan.getMaximumRadius()) + CommConstants.BLANK_SPACE + scenarioAreaPlan.getMaximumRadiusUnit());
            }
            // 最小半径单位
            if (ObjectUtil.isNotNull(scenarioAreaPlan.getMinimumRadius())) {
                areaPlanVO.setMinimum_radius(NumberUtils.processDecimalScaleFive(scenarioAreaPlan.getMinimumRadius()) + CommConstants.BLANK_SPACE + scenarioAreaPlan.getMinimumRadiusUnit());
            }
            // 填充颜色
            String fillColor = scenarioAreaPlan.getFillColor();
            color = buildColor(fillColor);
            areaPlanVO.setFill_color(color);

            // 边界颜色
            String boundaryColor = scenarioAreaPlan.getBoundaryColor();
            color = buildColor(boundaryColor);
            areaPlanVO.setLine_color(color);

            if (AreaPlanTypeEnum.GRID.getCode().equals(scenarioAreaPlan.getAreaType())) {
                List<List<Point3D>> lists = EarthPositionCalculateUtil.pointListByGrid(scenarioAreaPlan.getLeftLongitude().doubleValue(), scenarioAreaPlan.getLeftLatitude().doubleValue(), scenarioAreaPlan.getGridLength().doubleValue(), scenarioAreaPlan.getCrosswise(), scenarioAreaPlan.getLengthways());
                for (int j = 0; j < lists.size(); j++) {
                    List<Point3D> list = lists.get(j);
                    // copy
                    ScenarioAreaPlanVO areaPlanGrid = BeanUtil.toBean(areaPlanVO, ScenarioAreaPlanVO.class);
                    // 列表设置回
                    areaPlanGrid.setZoneType(AreaPlanTypeEnum.POLYHEDRON.getCode());
                    areaPlanGrid.setZoneName(scenarioAreaPlan.getAreaName() + "_" + (j + 1));
                    List<Point> pointList = list.stream().map(item -> {
                        Point point = new Point();
                        point.setLatitude(NumberUtils.roundDecimals(new BigDecimal(item.getY()),4));
                        point.setLongitude(NumberUtils.roundDecimals(new BigDecimal(item.getX()),4));
                        return point;
                    }).collect(Collectors.toList());
                    areaPlanGrid.setPointLists(pointList);
                    result.add(areaPlanGrid);
                }
                continue;
            }
            result.add(areaPlanVO);
            if (!areaBoundaryPointMap.containsKey(scenarioAreaPlan.getId())) {
                continue;
            }
            List<ScenarioAreaBoundaryPoint> scenarioAreaBoundaryPoints = areaBoundaryPointMap.get(scenarioAreaPlan.getId());
            List<Point> points = BeanUtil.copyToList(scenarioAreaBoundaryPoints, Point.class);
            areaPlanVO.setPointLists(points);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAreaPlan(List<GenerateScenarioSaveRequest.AreaModel> areaList, Long scenarioId, Long versionId) {
        if (CollUtil.isEmpty(areaList)) {
            return;
        }
        for (GenerateScenarioSaveRequest.AreaModel areaModel : areaList) {
            ScenarioAreaPlan scenarioAreaPlan = BeanUtil.toBean(areaModel, ScenarioAreaPlan.class);
            String areaType = AreaPlanTypeEnum.getCodeByDesc(scenarioAreaPlan.getAreaType());
            scenarioAreaPlan.setAreaType(areaType);
            scenarioAreaPlan.setScenarioId(scenarioId);
            scenarioAreaPlan.setVersionId(versionId);
            save(scenarioAreaPlan);

            // 保存边界点
            List<Point> boundaryPoint = areaModel.getBoundaryPoint();
            areaBoundaryPointService.saveBoundaryPoint(boundaryPoint,scenarioAreaPlan.getId(),scenarioId,versionId);
        }
    }

    private ScenarioAreaPlanVO.Color buildColor(String colorStr) {
        ScenarioAreaPlanVO.Color color = null;
        if (StrUtils.isNotBlank(colorStr)) {
            String[] split = colorStr.split(CommConstants.BLANK_SPACE);
            color = new ScenarioAreaPlanVO.Color();
            color.setR(split[0]);
            color.setG(split[1]);
            color.setB(split[2]);
            if (split.length > 3) {
                color.setA(split[3]);
            }
        }
        return color;
    }

    @Override
    public ScenarioAreaPlan convertAreaPlan(ScenarioAreaPlanAddForm areaPlanAddForm) {
        ScenarioAreaPlan areaPlan = new ScenarioAreaPlan();
        areaPlan.setScenarioId(areaPlanAddForm.getScenarioId());
        String zoneName = areaPlanAddForm.getZoneName();
        areaPlan.setAreaName(zoneName);

        String zoneType = areaPlanAddForm.getZoneType();
        areaPlan.setAreaType(zoneType);

        // 中心经度
        String centerLongitude = areaPlanAddForm.getPositionLon();
        if (StrUtils.isNotBlank(centerLongitude)) {
            areaPlan.setCenterLongitude(new BigDecimal(centerLongitude));
        }


        // 中心纬度
        String centerLatitude = areaPlanAddForm.getPositionLat();
        if (StrUtils.isNotBlank(centerLatitude)) {
            areaPlan.setCenterLatitude(new BigDecimal(centerLatitude));
        }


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

        initDefault(areaPlan);
        return areaPlan;
    }

    private ScenarioAreaPlan validateExist(Long id) {
        ScenarioAreaPlan areaPlan = getById(id);
        if (ObjectUtil.isNull(areaPlan)) {
            throw new ServiceException("区域规划数据不存在");
        }
        return areaPlan;
    }

    private LambdaQueryWrapper<ScenarioAreaPlan> buildLambdaQueryWrapper(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioAreaPlan.class)
                .eq(ScenarioAreaPlan::getScenarioId, scenarioId)
                .eq(ScenarioAreaPlan::getVersionId,versionId);
    }
}
