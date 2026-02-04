package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.area.*;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.Point;
import com.vire.code.base.enums.AreaPlanTypeEnum;
import com.vire.code.base.utils.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.asset.center.entity.model.AreaLibrary;
import com.vire.code.asset.center.entity.model.AreaLibraryBoundaryPoint;
import com.vire.code.asset.center.entity.vo.area.AreaLibraryVO;
import com.vire.code.asset.center.mapper.AreaLibraryMapper;
import com.vire.code.asset.center.service.IAreaLibraryBoundaryPointService;
import com.vire.code.asset.center.service.IAreaLibraryService;
import javafx.geometry.Point3D;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 全局区域规划表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Service
public class AreaLibraryServiceImpl extends ServiceImpl<AreaLibraryMapper, AreaLibrary> implements IAreaLibraryService {

    @Resource
    private IAreaLibraryBoundaryPointService areaLibraryBoundaryPointService;

    @Override
    public Page<AreaLibraryVO> selectPage(Page<AreaLibrary> page, AreaLibrarySearchForm areaLibrarySearchForm) {
        LambdaQueryWrapper<AreaLibrary> queryWrapper = buildLambdaQueryWrapper(areaLibrarySearchForm.getAreaName());
        Page<AreaLibrary> libraryPage = page(page, queryWrapper);
        List<AreaLibrary> records = libraryPage.getRecords();
        Page<AreaLibraryVO> resultPage = new Page<>(libraryPage.getCurrent(),libraryPage.getSize(),libraryPage.getTotal());
        if (CollUtils.isNotEmpty(records)) {
            Map<Long, List<AreaLibraryBoundaryPoint>> areaBoundaryPointMap = areaLibraryBoundaryPointService.selectMap();
            List<AreaLibraryVO> areaLibraryList = convertScenarioAreaPlanVO(records, areaBoundaryPointMap,true);
            resultPage.setRecords(areaLibraryList);
        }
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(AreaLibraryDeleteForm areaLibraryDeleteForm) {
        List<Long> idList = areaLibraryDeleteForm.getIdList();
        if (CollUtils.isEmpty(idList)) {
            throw new ServiceException("请选择要删除的数据");
        }
        removeByIds(idList);
    }

    @Override
    public void editAreaPlanGrid(AreaLibraryAddGridForm areaLibraryAddGridForm) {
        if (ObjectUtil.isNull(areaLibraryAddGridForm.getId())) {
            throw new ServiceException("ID不能为空");
        }
        AreaLibrary scenarioAreaPlan = buildAreaPlanGrid(areaLibraryAddGridForm);
        updateById(scenarioAreaPlan);
    }

    @Override
    public List<AreaLibraryVO> list(AreaLibrarySearchForm areaLibrarySearchForm) {
        LambdaQueryWrapper<AreaLibrary> queryWrapper = buildLambdaQueryWrapper(areaLibrarySearchForm.getAreaName());
        List<AreaLibrary> scenarioGlobalAreaPlans = list(queryWrapper);
        Map<Long, List<AreaLibraryBoundaryPoint>> areaBoundaryPointMap = areaLibraryBoundaryPointService.selectMap();
        return convertScenarioAreaPlanVO(scenarioGlobalAreaPlans,areaBoundaryPointMap,false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(AreaLibraryAddForm areaLibraryAddForm) {
        // 保存全局区域规划
        AreaLibrary areaLibrary = convertAreaPlan(areaLibraryAddForm);
        save(areaLibrary);

        // 保存边界点
        List<AreaLibraryBoundaryPoint> areaBoundaryPointList = convertAreaBoundaryPoint(areaLibraryAddForm.getPointLists(),areaLibrary.getId());
        areaLibraryBoundaryPointService.saveBatch(areaBoundaryPointList);
    }

    @Override
    public void saveAreaPlanGrid(AreaLibraryAddGridForm areaLibraryAddGridForm) {
        AreaLibrary scenarioAreaPlan = buildAreaPlanGrid(areaLibraryAddGridForm);
        save(scenarioAreaPlan);
    }

    @Override
    public void update(AreaLibraryEditForm areaLibraryEditForm) {
        validateExist(areaLibraryEditForm.getId());
        AreaLibrary areaLibrary = BeanUtil.toBean(areaLibraryEditForm, AreaLibrary.class);
        updateById(areaLibrary);

        List<AreaLibraryBoundaryPoint> points = convertAreaBoundaryPoint(areaLibraryEditForm.getPointLists(), areaLibrary.getId());
        areaLibraryBoundaryPointService.update(points,areaLibrary.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(AreaLibraryDeleteForm areaLibraryDeleteForm) {
        Long id = areaLibraryDeleteForm.getId();
        removeById(id);
        areaLibraryBoundaryPointService.delete(id);
    }

    public AreaLibrary buildAreaPlanGrid(AreaLibraryAddGridForm areaLibraryAddGridForm) {
        // 左上角顶点的坐标
        AreaLibraryAddGridForm.Point leftPoint = areaLibraryAddGridForm.getLeftPoint();
        Double longitude = leftPoint.getLongitude();
        Double latitude = leftPoint.getLatitude();
        Integer xCount = areaLibraryAddGridForm.getXaxisCount();
        Integer yCount = areaLibraryAddGridForm.getYaxisCount();

        AreaLibrary areaPlan = new AreaLibrary();
        areaPlan.setAreaName(areaLibraryAddGridForm.getZoneNamePrefix());
        areaPlan.setAreaType(AreaPlanTypeEnum.GRID.getCode());
        areaPlan.setLeftLongitude(new BigDecimal(longitude));
        areaPlan.setLeftLatitude(new BigDecimal(latitude));
        areaPlan.setGridLength(new BigDecimal(areaLibraryAddGridForm.getCellLength()));
        areaPlan.setCrosswise(xCount);
        areaPlan.setLengthways(yCount);

        if (StrUtils.isNotBlank(areaLibraryAddGridForm.getMinimumAltitude())) {
            String[] split = StrUtils.splitValidate(areaLibraryAddGridForm.getMinimumAltitude(), CommonConstants.SPACE, 2);
            areaPlan.setMinAltitude(new BigDecimal(split[0]));
            areaPlan.setMinAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(areaLibraryAddGridForm.getMaximumAltitude())) {
            String[] split = StrUtils.splitValidate(areaLibraryAddGridForm.getMaximumAltitude(), CommonConstants.SPACE, 2);
            areaPlan.setMaxAltitude(new BigDecimal(split[0]));
            areaPlan.setMaxAltitudeUnit(split[1]);
        }
        if (StrUtils.isNotBlank(areaLibraryAddGridForm.getHeading())) {
            String[] split = StrUtils.splitValidate(areaLibraryAddGridForm.getHeading(), CommonConstants.SPACE, 2);
            areaPlan.setAzimuth(new BigDecimal(split[0]));
            areaPlan.setAzimuthUnit(split[1]);
        }
        areaPlan.setFillColor(areaLibraryAddGridForm.getFillColor());
        areaPlan.setBoundaryColor(areaLibraryAddGridForm.getLineColor());
        return areaPlan;
    }

    public List<AreaLibraryBoundaryPoint> convertAreaBoundaryPoint(List<Point> pointLists, Long areaPlanId) {
        List<AreaLibraryBoundaryPoint> result = new ArrayList<>();
        AreaLibraryBoundaryPoint areaBoundaryPoint;
        if (CollUtil.isEmpty(pointLists)) {
            return result;
        }
        for (Point point : pointLists) {
            areaBoundaryPoint = new AreaLibraryBoundaryPoint();
            areaBoundaryPoint.setAreaPlanId(areaPlanId);
            result.add(areaBoundaryPoint);

            BigDecimal longitude = point.getLongitude();
            BigDecimal latitude = point.getLatitude();
            areaBoundaryPoint.setLongitude(longitude);
            areaBoundaryPoint.setLatitude(latitude);
        }
        return result;
    }

    public AreaLibrary convertAreaPlan(AreaLibraryAddForm areaLibraryAddForm) {
        AreaLibrary areaLibrary = new AreaLibrary();
        String zoneName = areaLibraryAddForm.getZoneName();
        areaLibrary.setAreaName(zoneName);

        String zoneType = areaLibraryAddForm.getZoneType();
        areaLibrary.setAreaType(zoneType);

        // 中心经度
        String centerLongitude = areaLibraryAddForm.getPositionLon();
        if (StrUtils.isNotBlank(centerLongitude)) {
            areaLibrary.setCenterLongitude(new BigDecimal(centerLongitude));
        }


        // 中心纬度
        String centerLatitude = areaLibraryAddForm.getPositionLat();
        if (StrUtils.isNotBlank(centerLatitude)) {
            areaLibrary.setCenterLatitude(new BigDecimal(centerLatitude));
        }


        // 最小半径
        String minimumRadius = areaLibraryAddForm.getMinimumRadius();
        if (StrUtils.isNotBlank(minimumRadius)) {
            String[] split = StrUtils.splitValidate(minimumRadius, CommonConstants.SPACE, 2);
            areaLibrary.setMinimumRadius(new BigDecimal(split[0]));
            areaLibrary.setMinimumRadiusUnit(split[1]);
        }

        // 最大半径
        String maximumRadius = areaLibraryAddForm.getMaximumRadius();
        if (StrUtils.isNotBlank(maximumRadius)) {
            String[] split = StrUtils.splitValidate(maximumRadius, CommonConstants.SPACE, 2);
            areaLibrary.setMaximumRadius(new BigDecimal(split[0]));
            areaLibrary.setMaximumRadiusUnit(split[1]);
        }


        // 起始角度
        String startAngle = areaLibraryAddForm.getStartAngle();
        if (StrUtils.isNotBlank(startAngle)) {
            String[] split = StrUtils.splitValidate(startAngle, CommonConstants.SPACE, 2);
            areaLibrary.setStartAngle(new BigDecimal(split[0]));
            areaLibrary.setStartAngleUnit(split[1]);
        }

        // 终止角度
        String endAngle = areaLibraryAddForm.getStopAngle();
        if (StrUtils.isNotBlank(endAngle)) {
            String[] split = StrUtils.splitValidate(endAngle, CommonConstants.SPACE, 2);
            areaLibrary.setEndAngle(new BigDecimal(split[0]));
            areaLibrary.setEndAngleUnit(split[1]);
        }

        // 横轴长度
        String horizontalLength = areaLibraryAddForm.getLateralAxis();
        if (StrUtils.isNotBlank(horizontalLength)) {
            String[] split = StrUtils.splitValidate(horizontalLength, CommonConstants.SPACE, 2);
            areaLibrary.setHorizontalLength(new BigDecimal(split[0]));
            areaLibrary.setHorizontalLengthUnit(split[1]);
        }


        // 纵轴长度
        String verticalLength = areaLibraryAddForm.getLongitudinalAxis();
        if (StrUtils.isNotBlank(verticalLength)) {
            String[] split = StrUtils.splitValidate(verticalLength, CommonConstants.SPACE, 2);
            areaLibrary.setVerticalLength(new BigDecimal(split[0]));
            areaLibrary.setVerticalLengthUnit(split[1]);
        }

        String minimumAltitude = areaLibraryAddForm.getMinimumAltitude();
        if (StrUtils.isNotBlank(minimumAltitude)) {
            String[] split = StrUtils.splitValidate(minimumAltitude, CommonConstants.SPACE, 2);
            areaLibrary.setMinAltitude(new BigDecimal(split[0]));
            areaLibrary.setMinAltitudeUnit(split[1]);
        }

        String maximumAltitude = areaLibraryAddForm.getMaximumAltitude();
        if (StrUtils.isNotBlank(maximumAltitude)) {
            String[] split = StrUtils.splitValidate(maximumAltitude, CommonConstants.SPACE, 2);
            areaLibrary.setMaxAltitude(new BigDecimal(split[0]));
            areaLibrary.setMaxAltitudeUnit(split[1]);
        }


        String heading = areaLibraryAddForm.getHeading();
        if (StrUtils.isNotBlank(heading)) {
            String[] split = StrUtils.splitValidate(heading, CommonConstants.SPACE, 2);
            areaLibrary.setAzimuth(new BigDecimal(split[0]));
            areaLibrary.setAzimuthUnit(split[1]);
        }

        String fillColor = areaLibraryAddForm.getFillColor();
        areaLibrary.setFillColor(fillColor);

        String lineColor = areaLibraryAddForm.getLineColor();
        areaLibrary.setBoundaryColor(lineColor);

        initDefault(areaLibrary);
        return areaLibrary;
    }

    private void initDefault(AreaLibrary areaLibrary) {
        // 椭圆 或 圆柱体
        if (AreaPlanTypeEnum.CYLINDROID.getCode().equals(areaLibrary.getAreaType()) || AreaPlanTypeEnum.CYLINDER.getCode().equals(areaLibrary.getAreaType())) {
            if (ObjectUtil.isNull(areaLibrary.getStartAngle())) {
                areaLibrary.setStartAngle(new BigDecimal("0"));
                areaLibrary.setStartAngleUnit("degrees");
            }
            if (ObjectUtil.isNull(areaLibrary.getEndAngle())) {
                areaLibrary.setEndAngle(new BigDecimal("360"));
                areaLibrary.setEndAngleUnit("degrees");
            }
        }
    }



    public List<AreaLibraryVO> convertScenarioAreaPlanVO(List<AreaLibrary> areaPlanList,Map<Long, List<AreaLibraryBoundaryPoint>> areaBoundaryPointMap,boolean isConvertAreaType) {
        if (CollUtil.isEmpty(areaPlanList)) {
            return null;
        }
        List<AreaLibraryVO> result = new ArrayList<>();
        AreaLibraryVO areaLibraryVO;
        AreaLibraryVO.Color color;
        for (AreaLibrary areaLibrary : areaPlanList) {
            areaLibraryVO = new AreaLibraryVO();


            areaLibraryVO.setId(areaLibrary.getId());
            areaLibraryVO.setZoneName(areaLibrary.getAreaName());
            areaLibraryVO.setZoneType(isConvertAreaType ? AreaPlanTypeEnum.getDesc(areaLibrary.getAreaType()) : areaLibrary.getAreaType());
            Point areaPlanPoint = new Point();
            areaLibraryVO.setPosition(areaPlanPoint);

            if (ObjectUtil.isNotNull(areaLibrary.getMaxAltitude())) {
                areaLibraryVO.setMaximum_altitude(NumberUtils.processDecimalScaleFive(areaLibrary.getMaxAltitude()) + CommonConstants.SPACE + areaLibrary.getMaxAltitudeUnit());
            }
            if (ObjectUtil.isNotNull(areaLibrary.getMinAltitude())) {
                areaLibraryVO.setMinimum_altitude(NumberUtils.processDecimalScaleFive(areaLibrary.getMinAltitude()) + CommonConstants.SPACE + areaLibrary.getMinAltitudeUnit());
            }
            if (ObjectUtil.isNotNull(areaLibrary.getAzimuth())) {
                areaLibraryVO.setHeading(NumberUtils.processDecimalScaleFive(areaLibrary.getAzimuth()) + CommonConstants.SPACE + areaLibrary.getAzimuthUnit());
            }
            if (ObjectUtil.isNotNull(areaLibrary.getCenterLatitude())) {
                areaPlanPoint.setLatitude(NumberUtils.roundDecimals(areaLibrary.getCenterLatitude(), 4));
                areaLibraryVO.setPosition_lat(NumberUtils.roundDecimals(areaLibrary.getCenterLatitude(), 4));
            }
            if (ObjectUtil.isNotNull(areaLibrary.getCenterLongitude())) {
                areaPlanPoint.setLongitude(NumberUtils.roundDecimals(areaLibrary.getCenterLongitude(), 4));
                areaLibraryVO.setPosition_lon(NumberUtils.roundDecimals(areaLibrary.getCenterLongitude(), 4));
            }
            // 横轴长度
            if (ObjectUtil.isNotNull(areaLibrary.getHorizontalLength())) {
                areaLibraryVO.setLateral_axis(NumberUtils.processDecimalScaleFive(areaLibrary.getHorizontalLength()) + CommonConstants.SPACE + areaLibrary.getHorizontalLengthUnit());
            }
            // 纵轴长度
            if (ObjectUtil.isNotNull(areaLibrary.getVerticalLength())) {
                areaLibraryVO.setLongitudinal_axis(NumberUtils.processDecimalScaleFive(areaLibrary.getVerticalLength()) + CommonConstants.SPACE + areaLibrary.getVerticalLengthUnit());
            }
            // 最大半径单位
            if (ObjectUtil.isNotNull(areaLibrary.getMaximumRadius())) {
                areaLibraryVO.setMaximum_radius(NumberUtils.processDecimalScaleFive(areaLibrary.getMaximumRadius()) + CommonConstants.SPACE + areaLibrary.getMaximumRadiusUnit());
            }
            // 最小半径单位
            if (ObjectUtil.isNotNull(areaLibrary.getMinimumRadius())) {
                areaLibraryVO.setMinimum_radius(NumberUtils.processDecimalScaleFive(areaLibrary.getMinimumRadius()) + CommonConstants.SPACE + areaLibrary.getMinimumRadiusUnit());
            }
            // 填充颜色
            String fillColor = areaLibrary.getFillColor();
            color = buildColor(fillColor);
            areaLibraryVO.setFill_color(color);

            // 边界颜色
            String boundaryColor = areaLibrary.getBoundaryColor();
            color = buildColor(boundaryColor);
            areaLibraryVO.setLine_color(color);

            if (AreaPlanTypeEnum.GRID.getCode().equals(areaLibrary.getAreaType())) {
                List<List<Point3D>> lists = EarthPositionCalculateUtil.pointListByGrid(areaLibrary.getLeftLongitude().doubleValue(), areaLibrary.getLeftLatitude().doubleValue(), areaLibrary.getGridLength().doubleValue(), areaLibrary.getCrosswise(), areaLibrary.getLengthways());
                for (int j = 0; j < lists.size(); j++) {
                    List<Point3D> list = lists.get(j);
                    // copy
                    AreaLibraryVO areaPlanGrid = BeanUtil.toBean(areaLibraryVO, AreaLibraryVO.class);
                    // 列表设置回
                    areaPlanGrid.setZoneType(AreaPlanTypeEnum.POLYHEDRON.getCode());
                    areaPlanGrid.setZoneName(areaLibrary.getAreaName() + "_" + (j + 1));
                    List<Point> pointList = list.stream().map(item -> {
                        Point point = new Point();
                        point.setLatitude(NumberUtils.roundDecimals(new BigDecimal(item.getY()), 4));
                        point.setLongitude(NumberUtils.roundDecimals(new BigDecimal(item.getX()), 4));
                        return point;
                    }).collect(Collectors.toList());
                    areaPlanGrid.setPointLists(pointList);
                    result.add(areaPlanGrid);
                }
                continue;
            }
            result.add(areaLibraryVO);
            if (!areaBoundaryPointMap.containsKey(areaLibraryVO.getId())) {
                continue;
            }
            List<AreaLibraryBoundaryPoint> scenarioAreaBoundaryPoints = areaBoundaryPointMap.get(areaLibraryVO.getId());
            List<Point> points = BeanUtil.copyToList(scenarioAreaBoundaryPoints, Point.class);
            areaLibraryVO.setPointLists(points);
        }
        return result;
    }

    private LambdaQueryWrapper<AreaLibrary> buildLambdaQueryWrapper(String areaName) {
        LambdaQueryWrapper<AreaLibrary> queryWrapper = Wrappers.lambdaQuery(AreaLibrary.class);
        return LambdaQueryWrapperUtil.likeIgnoreCase(queryWrapper,"area_name",areaName);
    }

    private AreaLibraryVO.Color buildColor(String colorStr) {
        AreaLibraryVO.Color color = null;
        if (StrUtils.isNotBlank(colorStr)) {
            String[] split = colorStr.split(CommonConstants.SPACE);
            color = new AreaLibraryVO.Color();
            color.setR(split[0]);
            color.setG(split[1]);
            color.setB(split[2]);
            if (split.length > 3) {
                color.setA(split[3]);
            }
        }
        return color;
    }

    private void validateExist(@NotNull(message = "ID不能为空") Long id) {
        AreaLibrary areaLibrary = getById(id);
        if (ObjectUtil.isNull(areaLibrary)) {
            throw new ServiceException("区域库不存在");
        }
    }
}
