package com.vire.code.scenario.core.service.facade;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.FileUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.constans.ErrorConstants;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSaveAsForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.Scenario;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioTaskAllocation;
import com.vire.code.scenario.core.entity.model.version.Version;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanImportVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import com.vire.code.scenario.core.enums.AreaPlanTypeEnum;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.enums.CampEnum;
import com.vire.code.scenario.core.enums.BehaviorParamEnum;
import com.vire.code.scenario.core.feign.BehaviorFeign;
import com.vire.code.scenario.core.feign.InnerModelFeign;
import com.vire.code.scenario.core.feign.vo.Behavior;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.service.AbstractVersionServiceImpl;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.FeignUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

import static com.vire.code.base.utils.CoordinateUtils.*;
import static com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils.COMMON_PLATFORM_TYPE;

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

    private final IScenarioTaskAllocationService scenarioTaskAllocationService;

    private final BehaviorFeign behaviorFeign;

    private final InnerModelFeign innerModelFeign;

    private final IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService;

    public ScenarioFacade(IScenarioService scenarioService, IScenarioGroupService scenarioGroupService, ScenarioCache scenarioCache, IScenarioPlatformService platformService, IScenarioPlatformComponentService scenarioPlatformComponentService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioAreaPlanService areaPlanService, IScenarioCommandChainService chainCommandService, IScenarioTaskAllocationService scenarioTaskAllocationService, BehaviorFeign behaviorFeign, InnerModelFeign innerModelFeign, IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService) {
        this.scenarioService = scenarioService;
        this.scenarioCache = scenarioCache;
        this.platformService = platformService;
        this.scenarioPlatformComponentService = scenarioPlatformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.areaPlanService = areaPlanService;
        this.chainCommandService = chainCommandService;
        this.scenarioTaskAllocationService = scenarioTaskAllocationService;
        this.behaviorFeign = behaviorFeign;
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
    public ScenarioInfoVO importExcel(MultipartFile file,Long groupId) throws IOException {
        Workbook workBook = validateImportExcelFile(file);
        // 1.获取模型库所有模型
        ModelVO modelVO = FeignUtils.invokeAndGetData(innerModelFeign::getModelAll, ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        Map<String, Long> platformTypeMap = Collections.emptyMap();
        if (ObjectUtil.isNotNull(modelVO)) {
            platformTypeMap = CollUtils.listToMap(modelVO.getPlatformTypeList(), ModelVO.PlatformType::getName, ModelVO.PlatformType::getId);
        }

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
//        handlerTaskProcessor(workBook.getSheetAt(4),scenarioId,versionId,platformMap);
        workBook.close();
        return scenarioInfoVO;
    }

//    /**
//     * 新版处理器版本
//     * @param sheet sheet
//     * @param scenarioId 想定 ID
//     * @param versionId 版本 ID
//     * @param platformMap 平台 Map
//     */
//    private void handlerTaskProcessor(Sheet sheet,Long scenarioId,Long versionId,Map<String, Long> platformMap) {
//        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
//        StringBuilder sb = new StringBuilder();
//        ScenarioPlatformComponent platformComponent = null;
//        String prevBehaviorName = null;
//        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
//            Row row = sheet.getRow(i);
//            // 任务名称
//            String taskName = ExcelUtil.getStringCellValue(row, 0,evaluator);
//
//            if (StrUtils.isNotBlank(taskName)) {
//
//
//                String platformName = ExcelUtil.getStringCellValue(row, 1,evaluator);
//
//                platformComponent = new ScenarioPlatformComponent();
//                sb = new StringBuilder();
//
//                Long platformId = platformMap.get(platformName);
//
//            }
//
//            String paramName = ExcelUtil.getStringCellValue(row, 3,evaluator);
//            if (StrUtils.isBlank(paramName)) {
//                continue;
//            }
//            String paramValue = ExcelUtil.getStringCellValue(row, 4,evaluator);
//
//            String[] split = paramName.split(":");
//            String param = split[0];
//            String paramType = split[1];
//            if (BehaviorParamEnum.MAP.name().toLowerCase().equals(paramType)) {
//                split = paramValue.split(" ");
//                sb.append(StrUtils.getBlank(12)).append(CommConstants.BLANK_SPACE).append(param).append(".Set(\"").append(split[0]).append("\",").append(split[1]).append(");").append(System.lineSeparator());
//            } else {
//                sb.append(StrUtils.getBlank(12)).append(CommConstants.BLANK_SPACE).append(param).append("=").append(paramValue).append(System.lineSeparator());
//            }
//
//        }
//        saveTaskAllocation(scenarioTaskAllocation,prevBehaviorName,sb);
//    }

    private void saveTaskAllocation(ScenarioTaskAllocation scenarioTaskAllocation,String prevBehaviorName,StringBuilder sb) {
        if (ObjectUtil.isNull(scenarioTaskAllocation)) {
            return;
        }
        // 上次循环的数据
        if (StrUtils.isNotBlank(prevBehaviorName)) {
            sb.append(StrUtils.getBlank(8)).append("end_script_variables").append(System.lineSeparator());
            sb.append(StrUtils.getBlank(4)).append("end_advanced_behavior").append(System.lineSeparator());
        }
        scenarioTaskAllocation.setExtraScript(sb.toString());
        scenarioTaskAllocationService.save(scenarioTaskAllocation);
    }

    private void handlerArea(Sheet sheet,Long scenarioId) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        List<ScenarioAreaPlanAddForm> saveList = new ArrayList<>();
        ScenarioAreaPlanAddForm scenarioAreaPlanAddForm = null;
        List<ScenarioAreaPlanAddForm.Point> pointList = new ArrayList<>();
        ScenarioAreaPlanAddForm.Point point = null;

        String currentAreaType = null;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String areaType = ExcelUtil.getStringCellValue(row, 2,evaluator);
            if (StrUtils.isNotBlank(areaType)) {
                currentAreaType = areaType;
            }

            // 区域名称
            String areaName = ExcelUtil.getStringCellValue(row, 0,evaluator);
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
                String minimumAltitude = ExcelUtil.getStringCellValue(row, 3,evaluator);
                scenarioAreaPlanAddForm.setMinimumAltitude(minimumAltitude);

                // 最高高度
                String maximumAltitude = ExcelUtil.getStringCellValue(row, 4,evaluator);
                // 为 0 时不添加，脚本报错
                if (StrUtils.isNotBlank(maximumAltitude)) {
                    String[] split = maximumAltitude.split(" ");
                    String value = split[0];
                    if (!value.equals("0")) {
                        scenarioAreaPlanAddForm.setMaximumAltitude(maximumAltitude);
                    }
                }


                // 线框颜色
                String lineColor = ExcelUtil.getStringCellValue(row, 5,evaluator);
                scenarioAreaPlanAddForm.setLineColor(lineColor);

                // 填充颜色
                String fillColor = ExcelUtil.getStringCellValue(row, 6,evaluator);
                scenarioAreaPlanAddForm.setFillColor(fillColor);
                scenarioAreaPlanAddForm.setPointLists(pointList);
            }

            String lastParam = ExcelUtil.getStringCellValue(row, 8,evaluator);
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
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        Row currentRow = sheet.getRow(index);
        return ExcelUtil.getStringCellValue(currentRow,8,evaluator);
    }

    private void handlerRoute(Sheet sheet,Long scenarioId,Map<String,Long> platformMap) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        List<ScenarioRoutePlanImportVO> scenarioRoutePlanImportVOList = new ArrayList<>();
        ScenarioRoutePlanImportVO scenarioRoutePlanImportVO;
        String currentRouteName = null;
        String currentPlatformName = null;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (ObjectUtil.isNull(row)) {
                continue;
            }
            scenarioRoutePlanImportVO = new ScenarioRoutePlanImportVO();
            scenarioRoutePlanImportVOList.add(scenarioRoutePlanImportVO);
            // 路径名称
            String routeName = ExcelUtil.getStringCellValue(row, 0,evaluator);
            if (StrUtils.isNotBlank(routeName)) {
                currentRouteName = routeName;
            } else {
                routeName = currentRouteName;
            }
            scenarioRoutePlanImportVO.setRouteName(routeName);

            // 平台ID
            String platformName = ExcelUtil.getStringCellValue(row, 1,evaluator);
            if (StrUtils.isNotBlank(platformName)) {
                currentPlatformName = platformName;
            } else {
                platformName = currentPlatformName;
            }
            if (StrUtil.isNotBlank(platformName) && platformMap.containsKey(platformName)) {
                scenarioRoutePlanImportVO.setPlatformId(platformMap.get(platformName));
            }

            scenarioRoutePlanImportVO.setLatitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 2,evaluator)));
            scenarioRoutePlanImportVO.setLongitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 3,evaluator)));


            String altitude = ExcelUtil.getStringCellValue(row, 4,evaluator);
            if (StrUtils.isNotBlank(altitude)) {
                String[] split = StrUtils.splitValidate(altitude, " ", 2);
                scenarioRoutePlanImportVO.setAltitude(split[0] + " m");
            }


            String speed = ExcelUtil.getStringCellValue(row, 5,evaluator);
            if (StrUtils.isNotBlank(speed)) {
                String[] split = StrUtils.splitValidate(speed, " ", 2);
                scenarioRoutePlanImportVO.setSpeed(split[0] + " km/h");
            }

        }

        Map<String, List<ScenarioRoutePlanImportVO>> routeMap = CollUtils.groupBy(scenarioRoutePlanImportVOList, ScenarioRoutePlanImportVO::getRouteName);

        List<ScenarioRouteAddForm> scenarioAreaPlanAddFormList = getScenarioRouteAddFormList(routeMap,scenarioId);
        scenarioAreaPlanAddFormList.forEach(routePlanService::saveRoutePlan);
    }

    private List<ScenarioRouteAddForm> getScenarioRouteAddFormList(Map<String, List<ScenarioRoutePlanImportVO>> routeMap,Long scenarioId) {
        List<ScenarioPlatform> scenarioPlatformList = new ArrayList<>();
        List<ScenarioRouteAddForm> scenarioAreaPlanAddFormList = new ArrayList<>();
        ScenarioRouteAddForm scenarioRouteAddForm;
        ScenarioPlatform scenarioPlatform;
        for (Map.Entry<String, List<ScenarioRoutePlanImportVO>> entry : routeMap.entrySet()) {
            scenarioRouteAddForm = new ScenarioRouteAddForm();
            scenarioAreaPlanAddFormList.add(scenarioRouteAddForm);
            String key = entry.getKey();
            scenarioRouteAddForm.setRouteName(key);
            scenarioRouteAddForm.setScenarioId(scenarioId);
            List<ScenarioRoutePlanImportVO> value = entry.getValue();
            Long platformId = value.get(0).getPlatformId();
            scenarioRouteAddForm.setPlatformId(platformId);

            if (ObjectUtil.isNotNull(platformId)) {
                ScenarioRoutePlanImportVO scenarioRoutePlanImportVO = value.get(0);
                BigDecimal latitude = scenarioRoutePlanImportVO.getLatitude();
                BigDecimal longitude = scenarioRoutePlanImportVO.getLongitude();
                String altitude = scenarioRoutePlanImportVO.getAltitude();
                scenarioPlatform = new ScenarioPlatform();
                scenarioPlatformList.add(scenarioPlatform);
                scenarioPlatform.setId(platformId);
                scenarioPlatform.setLatitude(latitude);
                scenarioPlatform.setLongitude(longitude);
                scenarioPlatform.setAltitude(StrUtils.isNotBlank(altitude) ? new BigDecimal(altitude.split(" ")[0]) : null);
            }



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
        }
        platformService.updateBatchById(scenarioPlatformList);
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
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        Set<String> platformNameSet = new HashSet<>();
        List<ScenarioPlatform> scenarioPlatformList = new ArrayList<>();
        ScenarioPlatform scenarioPlatform;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String platformName = ExcelUtil.getStringCellValue(row, 0,evaluator);
            // 平台名称为空则认为改行数据为空,跳过
            if (StrUtils.isBlank(platformName)) {
                continue;
            }
            String platformType = ExcelUtil.getStringCellValue(row, 2,evaluator);
            if (!(COMMON_PLATFORM_TYPE).equals(platformType) && !platformTypeMap.containsKey(platformType)) {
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

            String camp = ExcelUtil.getStringCellValue(row, 1,evaluator);
            camp = CampEnum.getCamp(camp);
            scenarioPlatform.setCamp(camp);
            scenarioPlatform.setPlatformType(platformType);

            scenarioPlatform.setLatitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 3,evaluator)));
            scenarioPlatform.setLongitude(dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 4,evaluator)));

            scenarioPlatform.setLatitudeUnit("degrees"); // TODO
            scenarioPlatform.setLongitudeUnit("degrees"); // TODO

            String altitude = ExcelUtil.getStringCellValue(row, 5,evaluator);
            if (StrUtils.isNotBlank(altitude)) {
                String[] split = StrUtils.splitValidate(altitude, " ", 2);
                scenarioPlatform.setAltitude(new BigDecimal(split[0]));
                scenarioPlatform.setAltitudeUnit("m"); // TODO
            }

            String heading = ExcelUtil.getStringCellValue(row, 6,evaluator);
            if (StrUtils.isNotBlank(heading)) {
                String[] split = StrUtils.splitValidate(heading, " ", 2);
                scenarioPlatform.setHeading(new BigDecimal(split[0]));
                scenarioPlatform.setHeadingUnit("degrees");
            }
            platformService.save(scenarioPlatform);

            // 非通用平台查询模型库
            if (!COMMON_PLATFORM_TYPE.equals(platformType)) {
                Long platformTypeId = platformTypeMap.get(platformType);
                String model3DName = platformService.handlerPlatformType(platformTypeId, scenarioPlatform.getId(), scenarioId, versionId);
                scenarioPlatform.setIcon(model3DName);
                platformService.updateById(scenarioPlatform);
            }
        }
        List<Long> platformIdList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getId);
        scenarioPlatformComponentService.createDefaultMover(platformIdList,scenarioId,versionId);
        return CollUtils.listToMap(scenarioPlatformList, ScenarioPlatform::getPlatformName,ScenarioPlatform::getId);
    }

    private ScenarioInfoVO handlerScenario(Sheet sheet,Long groupId) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        ScenarioAddForm scenarioAddForm = new ScenarioAddForm();
        Row row = sheet.getRow(0);
        String value = ExcelUtil.getStringCellValue(row, 1,evaluator);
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
