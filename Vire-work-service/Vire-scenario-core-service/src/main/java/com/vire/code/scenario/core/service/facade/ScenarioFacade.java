package com.vire.code.scenario.core.service.facade;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.utils.CoordinateUtils;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.FileUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.ErrorConstants;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSaveAsForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.Scenario;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRoutePlan;
import com.vire.code.scenario.core.entity.model.version.Version;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanImportVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import com.vire.code.scenario.core.enums.AreaPlanTypeEnum;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.feign.InnerModelFeign;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.service.AbstractVersionServiceImpl;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.FeignUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.apache.poi.ss.usermodel.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

import static com.vire.code.base.utils.CoordinateUtils.*;

/**
 *
 * 想定服务类
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:44:38
 */

@Service
public class ScenarioFacade extends AbstractVersionServiceImpl {

    private final IScenarioService scenarioService;

    private final ScenarioCache scenarioCache;

    private final IScenarioPlatformService platformService;

    private final IScenarioPlatformComponentService scenarioPlatformComponentService;

    private final IScenarioEnvironmentalService environmentalService;

    private final IScenarioRoutePlanService routePlanService;

    private final IScenarioAreaPlanService areaPlanService;

    private final IScenarioCommandChainService chainCommandService;

    private final InnerModelFeign innerModelFeign;

    private final IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService;

    public ScenarioFacade(IScenarioService scenarioService, IScenarioGroupService scenarioGroupService, ScenarioCache scenarioCache, IScenarioPlatformService platformService, IScenarioPlatformComponentService scenarioPlatformComponentService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioAreaPlanService areaPlanService, IScenarioCommandChainService chainCommandService, InnerModelFeign innerModelFeign, IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService) {
        this.scenarioService = scenarioService;
        this.scenarioCache = scenarioCache;
        this.platformService = platformService;
        this.scenarioPlatformComponentService = scenarioPlatformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.areaPlanService = areaPlanService;
        this.chainCommandService = chainCommandService;
        this.innerModelFeign = innerModelFeign;
        this.scenarioSimulationParameterConfigService = scenarioSimulationParameterConfigService;
    }


    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO saveScenario(ScenarioAddForm scenarioAddForm) {
        ScenarioInfoVO scenarioInfoVO = new ScenarioInfoVO();
        scenarioInfoVO.setScenarioName(scenarioAddForm.getScenarioName());
        // 保存想定
        Long businessId = scenarioService.saveScenario(scenarioAddForm);
        // 初始化版本
        Long versionId = initial(businessId, BusinessTypeEnum.SCENARIO.getBusinessType());
        // 更改想定版本
        scenarioService.editUseVersion(businessId,versionId);
        // 添加进缓存
        scenarioCache.setCurrentVersionId(businessId,versionId);

        scenarioInfoVO.setId(businessId);
        scenarioInfoVO.setVersionId(versionId);
        return scenarioInfoVO;
    }

    public Map<Long, List<VersionVO>> selectMapByScenarioIdList(List<Long> scenariIdList) {
        LambdaQueryWrapper<Version> queryWrapper = buildLambdaQueryWrapper(scenariIdList, BusinessTypeEnum.SCENARIO.getBusinessType(), null);
        List<Version> list = list(queryWrapper);
        if (CollUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        List<VersionVO> versionVOList = BeanUtil.copyToList(list, VersionVO.class);
        return CollUtils.groupBy(versionVOList,VersionVO::getBusinessId);
    }

    @Override
    protected void handler(Long versionId, Long businessId) {
        scenarioService.editUseVersion(businessId,versionId);
    }

    public List<ScenarioVO> selectScenarioVOList(ScenarioSearchForm scenarioSearchForm) {
        List<ScenarioVO> scenarioVOS = scenarioService.selectScenarioVOList(scenarioSearchForm);
        if (CollUtils.isEmpty(scenarioVOS)) {
            return null;
        }
        List<Long> scenarioIdList = CollUtils.mapToList(scenarioVOS, ScenarioVO::getId);
        // 查询想定版本
        Map<Long, List<VersionVO>> versionMap = selectMapByScenarioIdList(scenarioIdList);
        scenarioVOS.forEach(item -> {
            if (versionMap.containsKey(item.getId())) {
                List<VersionVO> versionVOList = versionMap.get(item.getId());
                item.setVersionList(versionVOList);
            }
        });
        return scenarioVOS;
    }

    /**
     * 另存想定
     * @param scenarioSaveAsForm 想定数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAs(ScenarioSaveAsForm scenarioSaveAsForm) {
        Long scenarioId = scenarioSaveAsForm.getScenarioId();
        // 1.保存想定
        Long newScenarioId = scenarioService.copy(scenarioId,scenarioSaveAsForm.getScenarioName());
        // 2.初始化想定版本
        Long versionId = initial(newScenarioId, BusinessTypeEnum.SCENARIO.getBusinessType());
        // 3.保存平台、组件以及属性信息
        platformService.copy(scenarioId,newScenarioId,versionId,null);
        // 4.保存路径规划以及航点
        routePlanService.copy(scenarioId,newScenarioId,versionId,null,null);
        // 5.保存区域规划以及边界点
        areaPlanService.copy(scenarioId,newScenarioId,versionId);
        // 6.保存指挥链以及指挥链平台
        chainCommandService.copy(scenarioId,newScenarioId,versionId);
        // 7.保存环境
        environmentalService.copy(scenarioId,newScenarioId,versionId);
        // 8.保存事件
        scenarioSimulationParameterConfigService.copy(scenarioId,newScenarioId,versionId);
    }

    /**
     * 获取想定想定
     * @param scenarioId 想定 ID
     * @return 想定详细信息
     */
    public ScenarioInfoVO getInfo(Long scenarioId) {
        Scenario scenario = scenarioService.getById(scenarioId);
        return buildScenarioInfoVO(scenario);
    }


    private ScenarioInfoVO buildScenarioInfoVO(Scenario scenario) {
        if (ObjectUtil.isNull(scenario)) {
            return null;
        }
        ScenarioInfoVO scenarioInfoVO = BeanUtil.toBean(scenario, ScenarioInfoVO.class);
        // 查询想定版本
        List<Version> versionList = selectListByBusinessIdAndBusinessType(scenarioInfoVO.getId(),BusinessTypeEnum.SCENARIO.getBusinessType());
        List<VersionVO> versionVOList = BeanUtil.copyToList(versionList, VersionVO.class);
        scenarioInfoVO.setVersions(versionVOList);
        scenarioInfoVO.setStartUpFile(scenario.getStartUpTxt());
        return scenarioInfoVO;
    }

    /**
     * 导入想定
     * @param file 文件
     * @throws IOException IO
     */
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(MultipartFile file,Long groupId) throws IOException {
        Workbook workBook = validateImportExcelFile(file);
        // 1.获取模型库所有模型
        ModelVO modelVO = FeignUtils.invokeAndGetData(innerModelFeign::getModelAll, ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        if (ObjectUtil.isNull(modelVO) || CollUtils.isEmpty(modelVO.getPlatformTypeList())) {
            throw new ServiceException("模型库数据为空,请先在模型库中添加模型后再次导入");
        }
        Map<String, Long> platformTypeMap = CollUtils.listToMap(modelVO.getPlatformTypeList(), ModelVO.PlatformType::getName, ModelVO.PlatformType::getId);
        // 1.处理想定
        ScenarioInfoVO scenarioInfoVO = handlerScenario(workBook.getSheetAt(0),groupId);
        Long scenarioId = scenarioInfoVO.getId();
        Long versionId = scenarioInfoVO.getVersionId();
        // 2.处理兵力实体
        Map<String, Long> platformMap = handlerPlatform(workBook.getSheetAt(1), scenarioId, versionId,platformTypeMap);
        // 3.处理路径
        handlerRoute(workBook.getSheetAt(2),scenarioId,platformMap);
        // 4.处理区域
        handlerArea(workBook.getSheetAt(3),scenarioId);
        // 5.处理任务
        handlerTask(workBook.getSheetAt(4),scenarioId,versionId);
        workBook.close();
    }

    private void handlerTask(Sheet sheet,Long scenarioId,Long versionId) {

    }

    private void handlerArea(Sheet sheet,Long scenarioId) {
        List<ScenarioAreaPlanAddForm> saveList = new ArrayList<>();
        ScenarioAreaPlanAddForm scenarioAreaPlanAddForm = null;
        List<ScenarioAreaPlanAddForm.Point> pointList = new ArrayList<>();
        ScenarioAreaPlanAddForm.Point point = null;

        String currentAreaType = null;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String areaType = ExcelUtil.getStringCellValue(row, 2);
            if (StrUtils.isNotBlank(areaType)) {
                currentAreaType = areaType;
            }

            // 区域名称
            String areaName = ExcelUtil.getStringCellValue(row, 0);
            if (StrUtils.isNotBlank(areaName)) {
                pointList = new ArrayList<>();
                scenarioAreaPlanAddForm = new ScenarioAreaPlanAddForm();
                saveList.add(scenarioAreaPlanAddForm);
                scenarioAreaPlanAddForm.setScenarioId(scenarioId);
                scenarioAreaPlanAddForm.setZoneName(areaName);

                // TODO 暂不处理
//                String platformName = row.getCell(1).getStringCellValue();
//                if (StrUtils.isNotBlank(platformName)) {
//
//                }

                // 类型
                String type = AreaPlanTypeEnum.getCode(areaType);
                scenarioAreaPlanAddForm.setZoneType(type);

                // 最低高度
                String minimumAltitude = ExcelUtil.getStringCellValue(row, 3);
                scenarioAreaPlanAddForm.setMinimumAltitude(minimumAltitude);

                // 最高高度
                String maximumAltitude = ExcelUtil.getStringCellValue(row, 4);
                // 为 0 时不添加，脚本报错
                if (StrUtils.isNotBlank(maximumAltitude)) {
                    String[] split = maximumAltitude.split(" ");
                    String value = split[0];
                    if (!value.equals("0")) {
                        scenarioAreaPlanAddForm.setMaximumAltitude(maximumAltitude);
                    }
                }


                // 线框颜色
                String lineColor = ExcelUtil.getStringCellValue(row, 5);
                scenarioAreaPlanAddForm.setLineColor(lineColor);

                // 填充颜色
                String fillColor = ExcelUtil.getStringCellValue(row, 6);
                scenarioAreaPlanAddForm.setFillColor(fillColor);
                scenarioAreaPlanAddForm.setPointLists(pointList);
            }

            String lastParam = ExcelUtil.getStringCellValue(row, 8);
            if (StrUtils.isBlank(lastParam)) {
                continue;
            }

            String[] split = StrUtils.splitValidate(lastParam, " ", 2);
            // 多边体
            if (AreaPlanTypeEnum.POLYHEDRON.getImportType().equals(currentAreaType)) {
                point = new ScenarioAreaPlanAddForm.Point();
                BigDecimal longitude = dmsConvertBigDecimal(split[1]);
                point.setLongitude(longitude.toString());
                BigDecimal latitude = dmsConvertBigDecimal(split[0]);
                point.setLatitude(latitude.toString());
                pointList.add(point);
                continue;
            }


            if (ObjectUtil.isNull(scenarioAreaPlanAddForm)) {
                throw new ServiceException("区域格式错误");
            }

            scenarioAreaPlanAddForm.setPositionLon(dmsConvertBigDecimal(split[0]).toString());
            scenarioAreaPlanAddForm.setPositionLat(dmsConvertBigDecimal(split[1]).toString());

            // 方位角
            lastParam = getLastRowParam(sheet,i + 1);
            scenarioAreaPlanAddForm.setHeading(lastParam);

            if (AreaPlanTypeEnum.CYLINDER.getImportType().equals(areaType) || AreaPlanTypeEnum.SPHERE.getImportType().equals(areaType)) {
                // 最小半径
                lastParam = getLastRowParam(sheet,i + 2);
                scenarioAreaPlanAddForm.setMinimumRadius(lastParam);

                // 最大半径
                lastParam = getLastRowParam(sheet,i + 3);
                scenarioAreaPlanAddForm.setMaximumRadius(lastParam);
            } else if (AreaPlanTypeEnum.CYLINDROID.getImportType().equals(areaType)) {
                // 横轴长度
                lastParam = getLastRowParam(sheet,i + 2);
                scenarioAreaPlanAddForm.setLateralAxis(lastParam);

                // 纵轴长度
                lastParam = getLastRowParam(sheet,i + 3);
                scenarioAreaPlanAddForm.setLongitudinalAxis(lastParam);
            }

            // 起始角度
            lastParam = getLastRowParam(sheet,i + 4);
            scenarioAreaPlanAddForm.setStartAngle(lastParam);

            // 起始角度
            lastParam = getLastRowParam(sheet,i + 5);
            scenarioAreaPlanAddForm.setStopAngle(lastParam);

            i = i + 5;
        }
        saveList.forEach(areaPlanService::saveAreaPlan);
    }

    private String getLastRowParam(Sheet sheet,int index) {
        Row currentRow = sheet.getRow(index);
        return ExcelUtil.getStringCellValue(currentRow,8);
    }

    private void handlerRoute(Sheet sheet,Long scenarioId,Map<String,Long> platformMap) {

        List<ScenarioRoutePlanImportVO> scenarioRoutePlanImportVOList = new ArrayList<>();
        ScenarioRoutePlanImportVO scenarioRoutePlanImportVO;
        String currentRouteName = null;
        String currentPlatformName = null;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            scenarioRoutePlanImportVO = new ScenarioRoutePlanImportVO();
            scenarioRoutePlanImportVOList.add(scenarioRoutePlanImportVO);
            // 路径名称
            String routeName = ExcelUtil.getStringCellValue(row, 0);
            if (StrUtils.isNotBlank(routeName)) {
                currentRouteName = routeName;
            } else {
                routeName = currentRouteName;
            }
            scenarioRoutePlanImportVO.setRouteName(routeName);

            // 平台ID
            String platformName = ExcelUtil.getStringCellValue(row, 1);
            if (StrUtils.isNotBlank(platformName)) {
                currentPlatformName = platformName;
            } else {
                platformName = currentPlatformName;
            }
            if (StrUtil.isNotBlank(platformName) && platformMap.containsKey(platformName)) {
                scenarioRoutePlanImportVO.setPlatformId(platformMap.get(platformName));
            }

            scenarioRoutePlanImportVO.setLatitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 2)));
            scenarioRoutePlanImportVO.setLongitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 3)));


            String altitude = ExcelUtil.getStringCellValue(row, 4);
            String[] split = StrUtils.splitValidate(altitude, " ", 2);
            scenarioRoutePlanImportVO.setAltitude(split[0] + " m");

            String speed = ExcelUtil.getStringCellValue(row, 5);
            split = StrUtils.splitValidate(speed, " ", 2);
            scenarioRoutePlanImportVO.setSpeed(split[0] + " km/h");
        }

        Map<String, List<ScenarioRoutePlanImportVO>> routeMap = CollUtils.groupBy(scenarioRoutePlanImportVOList, ScenarioRoutePlanImportVO::getRouteName);

        List<ScenarioRouteAddForm> scenarioAreaPlanAddFormList = getScenarioRouteAddFormList(routeMap,scenarioId);
        scenarioAreaPlanAddFormList.forEach(routePlanService::saveRoutePlan);
    }

    private static List<ScenarioRouteAddForm> getScenarioRouteAddFormList(Map<String, List<ScenarioRoutePlanImportVO>> routeMap,Long scenarioId) {
        List<ScenarioRouteAddForm> scenarioAreaPlanAddFormList = new ArrayList<>();
        ScenarioRouteAddForm scenarioRouteAddForm;
        for (Map.Entry<String, List<ScenarioRoutePlanImportVO>> entry : routeMap.entrySet()) {
            scenarioRouteAddForm = new ScenarioRouteAddForm();
            scenarioAreaPlanAddFormList.add(scenarioRouteAddForm);
            String key = entry.getKey();
            scenarioRouteAddForm.setRouteName(key);
            scenarioRouteAddForm.setScenarioId(scenarioId);
            List<ScenarioRoutePlanImportVO> value = entry.getValue();
            scenarioRouteAddForm.setPlatformId(value.get(0).getPlatformId());

            List<TrackAddForm> trackAddFormList = new ArrayList<>();
            scenarioRouteAddForm.setTrackList(trackAddFormList);
            TrackAddForm trackAddForm;
            for (int i = 0; i < value.size(); i++) {
                ScenarioRoutePlanImportVO routePlanImportVO = value.get(i);
                trackAddForm = new TrackAddForm();
                trackAddFormList.add(trackAddForm);
                trackAddForm.setWayPointName("WayPoint_" + i);
                trackAddForm.setLatitude(routePlanImportVO.getLatitude());
                trackAddForm.setLongitude(routePlanImportVO.getLongitude());
                trackAddForm.setHeight(routePlanImportVO.getAltitude());
                trackAddForm.setSpeed(routePlanImportVO.getSpeed());
            }
            for (ScenarioRoutePlanImportVO routePlanImportVO : value) {

            }
        }
        return scenarioAreaPlanAddFormList;
    }

    private Workbook validateImportExcelFile(MultipartFile file) throws IOException {
        if (ObjectUtil.isNull(file)) {
            throw new ServiceException("导入文件为空");
        }
        String fileSuffix = FileUtils.getFileSuffix(file);
        if (!"xlsx".equals(fileSuffix)) {
            throw new ServiceException("只允许上传xlsx文件");
        }
        Workbook workBook = WorkbookFactory.create(file.getInputStream());
        int sheetNum = workBook.getNumberOfSheets();
        if (sheetNum < 5) {
            throw new ServiceException("文件格式不正确");
        }
        return workBook;
    }

    private Map<String, Long> handlerPlatform(Sheet sheet,Long scenarioId,Long versionId,Map<String, Long> platformTypeMap) {
        Set<String> platformNameSet = new HashSet<>();
        List<ScenarioPlatform> scenarioPlatformList = new ArrayList<>();
        ScenarioPlatform scenarioPlatform;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String platformName = ExcelUtil.getStringCellValue(row, 0);
            // 平台名称为空则认为改行数据为空,跳过
            if (StrUtils.isBlank(platformName)) {
                continue;
            }
            String platformType = ExcelUtil.getStringCellValue(row, 2);
            if (!platformTypeMap.containsKey(platformType)) {
                throw new ServiceException("模型库中不存在此类型:" + platformType + ",请在模型库添加后再次尝试");
            }

            scenarioPlatform = new ScenarioPlatform();
            scenarioPlatformList.add(scenarioPlatform);
            scenarioPlatform.setScenarioId(scenarioId);
            scenarioPlatform.setVersionId(versionId);


            if (!platformNameSet.contains(platformName)) {
                platformNameSet.add(platformName);
            } else {
                throw new ServiceException("平台名称重复");
            }
            scenarioPlatform.setPlatformName(platformName);
            scenarioPlatform.setCamp(ExcelUtil.getStringCellValue(row, 1));
            scenarioPlatform.setPlatformType(platformType);

            scenarioPlatform.setLatitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 3)));
            scenarioPlatform.setLongitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 4)));

            scenarioPlatform.setLatitudeUnit("degrees"); // TODO
            scenarioPlatform.setLongitudeUnit("degrees"); // TODO

            String altitude = ExcelUtil.getStringCellValue(row, 5);
            if (StrUtils.isNotBlank(altitude)) {
                String[] split = StrUtils.splitValidate(altitude, " ", 2);
                scenarioPlatform.setAltitude(new BigDecimal(split[0]));
                scenarioPlatform.setAltitudeUnit("m"); // TODO
            }

            String heading = ExcelUtil.getStringCellValue(row, 6);
            if (StrUtils.isNotBlank(heading)) {
                String[] split = StrUtils.splitValidate(heading, " ", 2);
                scenarioPlatform.setHeading(new BigDecimal(split[0]));
                scenarioPlatform.setHeadingUnit("degrees");
            }
            platformService.save(scenarioPlatform);

            Long platformTypeId = platformTypeMap.get(platformType);
            String model3DName = platformService.handlerPlatformType(platformTypeId, scenarioPlatform.getId(), scenarioId, versionId);
            scenarioPlatform.setIcon(model3DName);
            platformService.updateById(scenarioPlatform);
        }
        return CollUtils.listToMap(scenarioPlatformList, ScenarioPlatform::getPlatformName,ScenarioPlatform::getId);
    }

    private ScenarioInfoVO handlerScenario(Sheet sheet,Long groupId) {
        ScenarioAddForm scenarioAddForm = new ScenarioAddForm();
        Row row = sheet.getRow(0);
        String value = ExcelUtil.getStringCellValue(row, 1);
        scenarioAddForm.setScenarioName(value);
        scenarioAddForm.setGroupId(groupId);
        scenarioAddForm.setIsCase(0);

        return getSelf().saveScenario(scenarioAddForm);

        // TODO 开始时间、持续时间
    }

    public ScenarioFacade getSelf() {
        return SpringUtil.getBean(getClass());
    }
}
