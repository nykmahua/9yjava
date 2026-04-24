package com.vire.code.scenario.core.service.facade;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.entity.vo.ScenarioMessageVO;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.enums.AreaPlanTypeEnum;
import com.vire.code.base.utils.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.scenario.core.context.ScenarioContext;
import com.vire.code.scenario.core.context.ScenarioContextManager;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.*;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.entity.model.version.Version;
import com.vire.code.scenario.core.entity.vo.scenario.Point;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import com.vire.code.scenario.core.enums.*;
import com.vire.code.scenario.core.feign.BehaviorFeign;
import com.vire.code.scenario.core.feign.InnerModelFeign;
import com.vire.code.scenario.core.feign.PlatformTypeFeign;
import com.vire.code.scenario.core.feign.ScenarioCalculationFeign;
import com.vire.code.scenario.core.feign.dto.EllipseCalculationFormDTO;
import com.vire.code.scenario.core.feign.vo.PlatformTypeInfoVO;
import com.vire.code.scenario.core.feign.vo.Point3D;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.service.AbstractVersionServiceImpl;
import com.vire.code.scenario.core.utils.DateUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import com.vire.code.scenario.core.utils.scripts.GenerateScriptV2Utils;
import com.vire.code.utils.TimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
@Slf4j
public class ScenarioFacade extends AbstractVersionServiceImpl {

    private final IScenarioService scenarioService;

    private final ScenarioCache scenarioCache;

    private final IScenarioGroupService scenarioGroupService;

    private final IScenarioPlatformService platformService;

    private final IScenarioPlatformComponentService scenarioPlatformComponentService;

    private final IScenarioEnvironmentalService environmentalService;

    private final IScenarioRoutePlanService routePlanService;

    private final IScenarioAreaPlanService areaPlanService;

    private final IScenarioCommandChainService commandChainService;

    private final IScenarioTaskAllocationService scenarioTaskAllocationService;

    private final BehaviorFeign behaviorFeign;

    private final InnerModelFeign innerModelFeign;

    private final ScenarioCalculationFeign scenarioCalculationFeign;

    private final IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService;

    private final IScenarioPlatformInternalLinkService scenarioPlatformInternalLinkService;

    private final IScenarioPlatformExternalLinkService scenarioPlatformExternalLinkService;

    private final IScenarioNetworkConfigService scenarioNetworkConfigService;

    private final IGenerateScriptService generateScriptService;

    private final PlatformTypeFeign platformTypeFeign;

    private final HTTPUtils httpUtils;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private ScenarioAssistant scenarioAssistant;
    private GenerateScriptV2Utils generateScriptV2Utils;

    public ScenarioFacade(IScenarioService scenarioService, IScenarioGroupService scenarioGroupService, ScenarioCache scenarioCache, IScenarioGroupService scenarioGroupService1, IScenarioPlatformService platformService, IScenarioPlatformComponentService scenarioPlatformComponentService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioAreaPlanService areaPlanService, IScenarioCommandChainService commandChainService, IScenarioTaskAllocationService scenarioTaskAllocationService, BehaviorFeign behaviorFeign, InnerModelFeign innerModelFeign, ScenarioCalculationFeign scenarioCalculationFeign, IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService, IScenarioPlatformInternalLinkService scenarioPlatformInternalLinkService, IScenarioPlatformExternalLinkService scenarioPlatformExternalLinkService, IScenarioNetworkConfigService scenarioNetworkConfigService, IGenerateScriptService generateScriptService, PlatformTypeFeign platformTypeFeign, HTTPUtils httpUtils) {
        this.scenarioService = scenarioService;
        this.scenarioCache = scenarioCache;
        this.scenarioGroupService = scenarioGroupService1;
        this.platformService = platformService;
        this.scenarioPlatformComponentService = scenarioPlatformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.areaPlanService = areaPlanService;
        this.commandChainService = commandChainService;
        this.scenarioTaskAllocationService = scenarioTaskAllocationService;
        this.behaviorFeign = behaviorFeign;
        this.innerModelFeign = innerModelFeign;
        this.scenarioCalculationFeign = scenarioCalculationFeign;
        this.scenarioSimulationParameterConfigService = scenarioSimulationParameterConfigService;
        this.scenarioPlatformInternalLinkService = scenarioPlatformInternalLinkService;
        this.scenarioPlatformExternalLinkService = scenarioPlatformExternalLinkService;
        this.scenarioNetworkConfigService = scenarioNetworkConfigService;
        this.generateScriptService = generateScriptService;
        this.platformTypeFeign = platformTypeFeign;
        this.httpUtils = httpUtils;
    }


    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO saveScenario(ScenarioAddForm scenarioAddForm) {
        String time = TimeUtils.getNowTime();
        scenarioAddForm.setScenarioName(scenarioAddForm.getScenarioName() + "-" + time);
        scenarioService.validateNameExist(scenarioAddForm.getScenarioName());
        ScenarioInfoVO scenarioInfoVO = new ScenarioInfoVO();
        scenarioInfoVO.setScenarioName(scenarioAddForm.getScenarioName());
        // 保存想定
        Long businessId = scenarioService.saveScenario(scenarioAddForm);
        // 初始化版本
        Long versionId = initial(businessId, BusinessTypeEnum.SCENARIO.getBusinessType());
        // 更改想定版本
        scenarioService.editUseVersion(businessId, versionId);
        // 添加进缓存
        scenarioCache.setCurrentVersionId(businessId, versionId);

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
        return CollUtils.groupBy(versionVOList, VersionVO::getBusinessId);
    }

    @Override
    protected void handler(Long versionId, Long businessId) {
        scenarioService.editUseVersion(businessId, versionId);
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
     *
     * @param scenarioSaveAsForm 想定数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAs(ScenarioSaveAsForm scenarioSaveAsForm) {
        Long scenarioId = scenarioSaveAsForm.getScenarioId();
        // 1.保存想定
        Long newScenarioId = scenarioService.copy(scenarioId, scenarioSaveAsForm.getScenarioName());
        // 2.初始化想定版本
        Long versionId = initial(newScenarioId, BusinessTypeEnum.SCENARIO.getBusinessType());
        // 3.保存平台、组件以及属性信息
        platformService.copy(scenarioId, newScenarioId, versionId, null);
        // 4.保存路径规划以及航点
        routePlanService.copy(scenarioId, newScenarioId, versionId, null, null);
        // 5.保存区域规划以及边界点
        areaPlanService.copy(scenarioId, newScenarioId, versionId);
        // 6.保存指挥链以及指挥链平台
        commandChainService.copy(scenarioId, newScenarioId, versionId);
        // 7.保存环境
        environmentalService.copy(scenarioId, newScenarioId, versionId);
        // 8.保存事件
        scenarioSimulationParameterConfigService.copy(scenarioId, newScenarioId, versionId);
    }

    /**
     * 获取想定想定
     *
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
        List<Version> versionList = selectListByBusinessIdAndBusinessType(scenarioInfoVO.getId(), BusinessTypeEnum.SCENARIO.getBusinessType());
        List<VersionVO> versionVOList = BeanUtil.copyToList(versionList, VersionVO.class);
        scenarioInfoVO.setVersions(versionVOList);
        scenarioInfoVO.setStartUpFile(scenario.getStartUpTxt());
        return scenarioInfoVO;
    }

    /**
     * 导入想定
     *
     * @param file 文件
     * @throws IOException IO
     */
    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO importExcel(MultipartFile file, Long groupId) throws IOException {
        Workbook workBook = validateImportExcelFile(file);
        // 1.获取模型库所有模型
        ModelVO modelVO = FeignUtils.invokeAndGetData(innerModelFeign::getModelAll, ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        Map<String, Long> platformTypeMap = getPlatformTypeMap(modelVO);
        // 1.处理想定
        ScenarioInfoVO scenarioInfoVO = handlerScenario(workBook.getSheetAt(0), groupId);
        Long scenarioId = scenarioInfoVO.getId();
        Long versionId = scenarioInfoVO.getVersionId();
        // 2.处理兵力实体
        Map<String, Long> platformMap = handlerPlatform(workBook.getSheetAt(1), scenarioId, versionId, platformTypeMap);
        // 3.处理路径
        handlerRoute(workBook.getSheetAt(2), scenarioId, platformMap);
        // 4.处理区域
        handlerArea(workBook.getSheetAt(3), scenarioId);
        // 5.处理任务
        handlerTaskProcessor(workBook.getSheetAt(4), scenarioId, versionId, platformMap);
        workBook.close();
        return scenarioInfoVO;
    }

    /**
     * 新版处理器版本
     *
     * @param sheet       sheet
     * @param scenarioId  想定 ID
     * @param versionId   版本 ID
     * @param platformMap 平台 Map
     */
    private void handlerTaskProcessor(Sheet sheet, Long scenarioId, Long versionId, Map<String, Long> platformMap) {
        if (ObjectUtil.isNull(sheet)) {
            return;
        }
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();

        ScenarioPlatformComponent platformComponent = null;
        String currentProcessorScript = null;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            // 任务名称
            String taskName = ExcelUtil.getStringCellValue(row, 0, evaluator);
            // 如果首次获取的任务名称为空,则说明此 sheet 页无数据，break
            if (i == 1 && StrUtils.isBlank(taskName)) {
                break;
            }
            if (StrUtils.isNotBlank(taskName)) {
                savePlatformComponent(platformComponent, currentProcessorScript);
                String processorName = ProcessorScriptEnum.getProcessorName(taskName);
                currentProcessorScript = ProcessorScriptEnum.getProcessorScript(taskName);

                String platformName = ExcelUtil.getStringCellValue(row, 1, evaluator);
                Long platformId = platformMap.get(platformName);

                platformComponent = new ScenarioPlatformComponent();
                platformComponent.setScenarioId(scenarioId);
                platformComponent.setVersionId(versionId);
                platformComponent.setComponentType(PlatformComponentClassificationEnum.PROCESSOR.getComponentClassificationName());
                platformComponent.setIsPlatformTypeComponent(CommConstants.NO);
                platformComponent.setPlatformId(platformId);
                platformComponent.setComponentName("behavior_pro");
                platformComponent.setComponentOriginalName(processorName);

            }

            // 获取参数名称（中文）
            String paramDescription = ExcelUtil.getStringCellValue(row, 2, evaluator);
            if (StrUtils.isBlank(paramDescription)) {
                continue;
            }
            // 获取参数值与参数名(英文)
            String paramValue = ExcelUtil.getStringCellValue(row, 3, evaluator);
            String paramName = ProcessorParamEnum.getParamName(paramDescription);
            // 替换脚本值
            currentProcessorScript = ProcessorParamEnum.convertScriptParam(currentProcessorScript, paramName, paramValue);
        }
        savePlatformComponent(platformComponent, currentProcessorScript);
    }

    private void savePlatformComponent(ScenarioPlatformComponent platformComponent, String processorScript) {
        if (ObjectUtil.isNull(platformComponent)) {
            return;
        }
        // 上次循环的数据
        platformComponent.setExtraScript(processorScript);
        scenarioPlatformComponentService.save(platformComponent);
    }

    private void handlerArea(Sheet sheet, Long scenarioId) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();

        // 除网格外其他区域类型保存数据
        List<ScenarioAreaPlanAddForm> saveList = new ArrayList<>();
        List<ScenarioAreaPlanAddGridForm> planAddGridFormList = new ArrayList<>();
        ScenarioAreaPlanAddForm scenarioAreaPlanAddForm = null;
        List<Point> pointList = new ArrayList<>();
        Point point = null;
        // 网格区域
        String currentAreaType = null;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String areaType = ExcelUtil.getStringCellValue(row, 2, evaluator);
            if (StrUtils.isNotBlank(areaType)) {
                currentAreaType = areaType;
            }

            // 网格单独处理
            if (AreaPlanTypeEnum.GRID.getImportType().equals(currentAreaType)) {
                ScenarioAreaPlanAddGridForm scenarioAreaPlanAddGridForm = buildScenarioAreaPlanAddGridForm(sheet, row, evaluator, i, scenarioId);
                planAddGridFormList.add(scenarioAreaPlanAddGridForm);
                i += 4;
                continue;
            }

            // 区域名称
            String areaName = ExcelUtil.getStringCellValue(row, 0, evaluator);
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
                String minimumAltitude = ExcelUtil.getStringCellValue(row, 3, evaluator);
                scenarioAreaPlanAddForm.setMinimumAltitude(minimumAltitude);

                // 最高高度
                String maximumAltitude = ExcelUtil.getStringCellValue(row, 4, evaluator);
                // 为 0 时不添加，脚本报错
                if (StrUtils.isNotBlank(maximumAltitude)) {
                    String[] split = maximumAltitude.split(" ");
                    String value = split[0];
                    if (!value.equals("0")) {
                        scenarioAreaPlanAddForm.setMaximumAltitude(maximumAltitude);
                    }
                }


                // 线框颜色
                String lineColor = ExcelUtil.getStringCellValue(row, 5, evaluator);
                scenarioAreaPlanAddForm.setLineColor(lineColor);

                // 填充颜色
                String fillColor = ExcelUtil.getStringCellValue(row, 6, evaluator);
                scenarioAreaPlanAddForm.setFillColor(fillColor);
                scenarioAreaPlanAddForm.setPointLists(pointList);
            }

            String lastParam = ExcelUtil.getStringCellValue(row, 8, evaluator);
            if (StrUtils.isBlank(lastParam)) {
                continue;
            }

            String[] split = StrUtils.splitValidate(lastParam, " ", 2);
            // 多边体
            if (AreaPlanTypeEnum.POLYHEDRON.getImportType().equals(currentAreaType)) {
                point = new Point();
                BigDecimal longitude = dmsConvertBigDecimal(split[1]);
                point.setLongitude(longitude);
                BigDecimal latitude = dmsConvertBigDecimal(split[0]);
                point.setLatitude(latitude);
                pointList.add(point);
                continue;
            }


            if (ObjectUtil.isNull(scenarioAreaPlanAddForm)) {
                throw new ServiceException("区域格式错误");
            }

            scenarioAreaPlanAddForm.setPositionLon(dmsConvertBigDecimal(split[1]).toString());
            scenarioAreaPlanAddForm.setPositionLat(dmsConvertBigDecimal(split[0]).toString());

            // 方位角
            lastParam = getLastRowParam(sheet, i + 1);
            scenarioAreaPlanAddForm.setHeading(lastParam);

            if (AreaPlanTypeEnum.CYLINDER.getImportType().equals(areaType) || AreaPlanTypeEnum.SPHERE.getImportType().equals(areaType)) {
                // 最小半径
                lastParam = getLastRowParam(sheet, i + 2);
                scenarioAreaPlanAddForm.setMinimumRadius(lastParam);

                // 最大半径
                lastParam = getLastRowParam(sheet, i + 3);
                scenarioAreaPlanAddForm.setMaximumRadius(lastParam);
            } else if (AreaPlanTypeEnum.CYLINDROID.getImportType().equals(areaType)) {
                // 横轴长度
                lastParam = getLastRowParam(sheet, i + 2);
                scenarioAreaPlanAddForm.setLateralAxis(lastParam);

                // 纵轴长度
                lastParam = getLastRowParam(sheet, i + 3);
                scenarioAreaPlanAddForm.setLongitudinalAxis(lastParam);
            }

            // 起始角度
            lastParam = getLastRowParam(sheet, i + 4);
            scenarioAreaPlanAddForm.setStartAngle(lastParam);

            // 终止角度
            lastParam = getLastRowParam(sheet, i + 5);
            scenarioAreaPlanAddForm.setStopAngle(lastParam);

            i = i + 5;
        }
        saveList.forEach(areaPlanService::saveAreaPlan);
        planAddGridFormList.forEach(areaPlanService::saveAreaPlanGrid);
    }

    private ScenarioAreaPlanAddGridForm buildScenarioAreaPlanAddGridForm(Sheet sheet, Row row, FormulaEvaluator evaluator, int index, Long scenarioId) {
        ScenarioAreaPlanAddGridForm scenarioAreaPlanAddGridForm = new ScenarioAreaPlanAddGridForm();
        scenarioAreaPlanAddGridForm.setScenarioId(scenarioId);

        // 区域名称
        String areaName = ExcelUtil.getStringCellValue(row, 0, evaluator);
        scenarioAreaPlanAddGridForm.setZoneNamePrefix(areaName);

        // 最低高度
        String minimumAltitude = ExcelUtil.getStringCellValue(row, 3, evaluator);
        scenarioAreaPlanAddGridForm.setMinimumAltitude(minimumAltitude);


        // 最高高度
        String maximumAltitude = ExcelUtil.getStringCellValue(row, 4, evaluator);
        // 为 0 时不添加，脚本报错
        if (StringUtils.isNotBlank(maximumAltitude)) {
            String[] split = maximumAltitude.split(" ");
            String value = split[0];
            if (!value.equals("0")) {
                scenarioAreaPlanAddGridForm.setMaximumAltitude(maximumAltitude);
            }
        }


        // 线框颜色
        String lineColor = ExcelUtil.getStringCellValue(row, 5, evaluator);
        scenarioAreaPlanAddGridForm.setLineColor(lineColor);

        // 填充颜色
        String fillColor = ExcelUtil.getStringCellValue(row, 6, evaluator);
        scenarioAreaPlanAddGridForm.setFillColor(fillColor);

        String lastParam = ExcelUtil.getStringCellValue(row, 8, evaluator);
        if (StringUtils.isBlank(lastParam)) {
            return scenarioAreaPlanAddGridForm;
        }
        String[] split = lastParam.split(" ");

        ScenarioAreaPlanAddGridForm.Point leftPoint = new ScenarioAreaPlanAddGridForm.Point();

        leftPoint.setLatitude(dmsConvertBigDecimal(split[0]).doubleValue());
        leftPoint.setLongitude(dmsConvertBigDecimal(split[1]).doubleValue());
        scenarioAreaPlanAddGridForm.setLeftPoint(leftPoint);

        // 方位角
        lastParam = getLastRowParam(sheet, index + 1);
        scenarioAreaPlanAddGridForm.setHeading(lastParam);

        // 网格长度
        lastParam = getLastRowParam(sheet, index + 2);
        scenarioAreaPlanAddGridForm.setCellLength(Double.valueOf(lastParam));

        // 横轴网格数
        lastParam = getLastRowParam(sheet, index + 3);
        scenarioAreaPlanAddGridForm.setXaxisCount((int) Double.parseDouble(lastParam));

        // 纵轴网格数
        lastParam = getLastRowParam(sheet, index + 4);
        scenarioAreaPlanAddGridForm.setYaxisCount((int) Double.parseDouble(lastParam));
        return scenarioAreaPlanAddGridForm;
    }

    private String getLastRowParam(Sheet sheet, int index) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        Row currentRow = sheet.getRow(index);
        return ExcelUtil.getStringCellValue(currentRow, 8, evaluator);
    }

    private void handlerRoute(Sheet sheet, Long scenarioId, Map<String, Long> platformMap) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        List<ScenarioRouteAddForm> scenarioRouteAddFormList = new ArrayList<>();
        ScenarioRouteAddForm scenarioRouteAddForm;
        TrackAddForm trackAddForm;
        List<TrackAddForm> trackList = null;
        // 如果平台有路径，初始坐标使用路径第一个点
        List<ScenarioPlatform> scenarioPlatformList = new ArrayList<>();
        ScenarioPlatform scenarioPlatform;
        int index = 0;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (ObjectUtil.isNull(row)) {
                continue;
            }
            // 路径名称
            String routeName = ExcelUtil.getStringCellValue(row, 0, evaluator);
            String latitude = ExcelUtil.getStringCellValue(row, 3, evaluator);
            String longitude = ExcelUtil.getStringCellValue(row, 4, evaluator);
            String altitude = ExcelUtil.getStringCellValue(row, 5, evaluator);
            String speed = ExcelUtil.getStringCellValue(row, 6, evaluator);
            BigDecimal latitudeBigDecimal = dmsConvertBigDecimal(latitude);
            BigDecimal longitudeBigDecimal = dmsConvertBigDecimal(longitude);

            if (StringUtils.isNotBlank(routeName)) {
                index = 0;
                String routeType = ExcelUtil.getStringCellValue(row, 1, evaluator);
                String platformName = ExcelUtil.getStringCellValue(row, 2, evaluator);
                scenarioRouteAddForm = new ScenarioRouteAddForm();
                trackList = new ArrayList<>();
                scenarioRouteAddForm.setTrackList(trackList);
                scenarioRouteAddFormList.add(scenarioRouteAddForm);
                scenarioRouteAddForm.setScenarioId(scenarioId);
                scenarioRouteAddForm.setRouteName(routeName);
                // 平台ID
                if (StrUtil.isNotBlank(platformName) && platformMap.containsKey(platformName)) {
                    Long platformId = platformMap.get(platformName);
                    scenarioRouteAddForm.setPlatformId(platformId);
                    scenarioPlatform = new ScenarioPlatform();
                    scenarioPlatformList.add(scenarioPlatform);
                    scenarioPlatform.setId(platformId);
                    scenarioPlatform.setLongitude(longitudeBigDecimal);
                    scenarioPlatform.setLatitude(latitudeBigDecimal);

                    if (StringUtils.isNotBlank(altitude)) {
                        String[] split = altitude.split(" ");
                        scenarioPlatform.setAltitude(new BigDecimal(split[0]));
                    }
                }
                // 8字形轨迹或跑道形轨迹
                if (!RouteTypeEnum.ORDINARY_TRAJECTORY.getRouteType().equals(routeType) && RouteTypeEnum.contains(routeType)) {
                    List<TrackAddForm> trackAddFormList = buildTrackAddFormList(row, sheet, evaluator, i, latitudeBigDecimal, longitudeBigDecimal, altitude, speed, routeType);
                    scenarioRouteAddForm.setTrackList(trackAddFormList);

                    if (RouteTypeEnum.CIRCULAR_TRACE.getRouteType().equals(routeType)) {
                        i += 2;
                    } else {
                        i += 3;
                    }
                    continue;
                }
            }

            // 普通轨迹
            if (trackList == null) {
                throw new ServiceException("轨迹集合为空");
            }
            trackAddForm = new TrackAddForm();
            trackAddForm.setWayPointName("Waypoint_" + index++);
            trackAddForm.setLongitude(longitudeBigDecimal);
            trackAddForm.setLatitude(latitudeBigDecimal);
            trackAddForm.setHeight(altitude);
            trackAddForm.setSpeed(speed);
            trackList.add(trackAddForm);
        }
        scenarioRouteAddFormList.forEach(routePlanService::saveRoutePlan);

        // 更新平台经纬高
        platformService.updateBatchById(scenarioPlatformList);
    }

    private List<TrackAddForm> buildTrackAddFormList(Row row, Sheet sheet, FormulaEvaluator evaluator, int index, BigDecimal latitude, BigDecimal longitude, String altitude, String speed, String routeType) {
        EllipseCalculationFormDTO ellipseCalculationFormDTO = buildEllipseCalculationFormDTO(row, sheet, evaluator, index, latitude, longitude, routeType);
        List<Point3D> point3DS = Collections.emptyList();
        if (RouteTypeEnum.FIGURE_EIGHT_TRAJECTORY.getRouteType().equals(routeType)) {
            point3DS = FeignUtils.invokeAndGetData(() -> scenarioCalculationFeign.getEight(ellipseCalculationFormDTO), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        } else if (RouteTypeEnum.RUNWAY_SHAPED_TRAJECTORY.getRouteType().equals(routeType)) {
            point3DS = FeignUtils.invokeAndGetData(() -> scenarioCalculationFeign.getEllipse(ellipseCalculationFormDTO), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        } else if (RouteTypeEnum.CIRCULAR_TRACE.getRouteType().equals(routeType)) {
            point3DS = FeignUtils.invokeAndGetData(() -> scenarioCalculationFeign.getRoundPoint(ellipseCalculationFormDTO), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        }
        return doBuildTrackAddFormList(altitude, speed, point3DS);
    }

    private static List<TrackAddForm> doBuildTrackAddFormList(String altitude, String speed, List<Point3D> point3DS) {
        List<TrackAddForm> trackAddFormList = new ArrayList<>();
        TrackAddForm trackAddForm;
        for (int i = 0; i < point3DS.size(); i++) {
            Point3D point3D = point3DS.get(i);
            trackAddForm = new TrackAddForm();
            trackAddFormList.add(trackAddForm);
            trackAddForm.setWayPointName("Waypoint_" + i);
            trackAddForm.setHeight(altitude);
            trackAddForm.setLatitude(new BigDecimal(point3D.getY()));
            trackAddForm.setLongitude(new BigDecimal(point3D.getX()));
            trackAddForm.setSpeed(speed);
        }
        return trackAddFormList;
    }

    private EllipseCalculationFormDTO buildEllipseCalculationFormDTO(Row row, Sheet sheet, FormulaEvaluator evaluator, int index, BigDecimal latitude, BigDecimal longitude, String routeType) {
        EllipseCalculationFormDTO ellipseCalculationFormDTO = new EllipseCalculationFormDTO();

        // 直道长度
        String paramValue = ExcelUtil.getStringCellValue(row, 8, evaluator);
        if (StringUtils.isNotBlank(paramValue)) {
            ellipseCalculationFormDTO.setEllipseLong(Double.parseDouble(paramValue));
        }

        // 弯道半径
        row = sheet.getRow(index + 1);
        paramValue = ExcelUtil.getStringCellValue(row, 8, evaluator);
        if (StringUtils.isNotBlank(paramValue)) {
            double radius = Double.parseDouble(paramValue);
            ellipseCalculationFormDTO.setEllipseShort(radius);
            ellipseCalculationFormDTO.setRadius(radius);
        }

        // 生成数量
        row = sheet.getRow(index + 2);
        paramValue = ExcelUtil.getStringCellValue(row, 8, evaluator);
        if (StringUtils.isNotBlank(paramValue)) {
            ellipseCalculationFormDTO.setSize((int) Double.parseDouble(paramValue));
        }

        // 角度
        if (RouteTypeEnum.RUNWAY_SHAPED_TRAJECTORY.getRouteType().equals(routeType) || RouteTypeEnum.FIGURE_EIGHT_TRAJECTORY.getRouteType().equals(routeType)) {
            row = sheet.getRow(index + 3);
            paramValue = ExcelUtil.getStringCellValue(row, 8, evaluator);
            if (StringUtils.isNotBlank(paramValue)) {
                ellipseCalculationFormDTO.setAngle(Double.parseDouble(paramValue));
            }
        }

        ellipseCalculationFormDTO.setLongitude(longitude.doubleValue());
        ellipseCalculationFormDTO.setLatitude(latitude.doubleValue());
        return ellipseCalculationFormDTO;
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

    private Map<String, Long> handlerPlatform(Sheet sheet, Long scenarioId, Long versionId, Map<String, Long> platformTypeMap) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        Set<String> platformNameSet = new HashSet<>();
        List<Long> platformIdList = new ArrayList<>();
        ScenarioPlatformAddForm addForm;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String platformName = ExcelUtil.getStringCellValue(row, 0, evaluator);
            // 平台名称为空则认为改行数据为空,跳过
            if (StrUtils.isBlank(platformName)) {
                continue;
            }
            String platformType = ExcelUtil.getStringCellValue(row, 2, evaluator);
            validatePlatformTypeExist(platformTypeMap, platformType);

            Long platformTypeId = platformTypeMap.get(platformType);


            if (!platformNameSet.contains(platformName)) {
                platformNameSet.add(platformName);
            } else {
                throw new ServiceException("平台名称重复");
            }

            String camp = ExcelUtil.getStringCellValue(row, 1, evaluator);

            BigDecimal latitude = dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 3, evaluator));
            BigDecimal longitude = dmsConvertBigDecimal(ExcelUtil.getStringCellValue(row, 4, evaluator));

            String altitudeStr = ExcelUtil.getStringCellValue(row, 5, evaluator);
            BigDecimal altitude = BigDecimal.ZERO;
            if (StringUtils.isNotBlank(altitudeStr)) {
                String[] split = StrUtils.splitValidate(altitudeStr, " ", 2);
                altitude = new BigDecimal(split[0]);
            }

            String headingStr = ExcelUtil.getStringCellValue(row, 6, evaluator);
            BigDecimal heading = BigDecimal.ZERO;
            String headingUnit = null;
            if (StringUtils.isNotBlank(headingStr)) {
                String[] split = StrUtils.splitValidate(headingStr, " ", 2);
                heading = new BigDecimal(split[0]);
                headingUnit = split[1];
            }
            addForm = convertPlatformAddForm(platformName, platformType, camp, latitude, longitude, altitude, "m", null, heading, headingUnit, null, null, null, null, platformTypeId, scenarioId);
            Long platformId = platformService.saveScenarioPlatform(addForm);
            platformIdList.add(platformId);
        }
        // 过滤出平台类型为通用平台类型，添加默认推进器，TODO 推进器类型需修改
        List<ScenarioPlatform> platformList = platformService.listByIds(platformIdList);
        List<Long> commPlatformIdList = platformList.stream()
                .filter(item -> COMMON_PLATFORM_TYPE.equals(item.getPlatformType()))
                .map(ScenarioPlatform::getId).collect(Collectors.toList());

        scenarioPlatformComponentService.createDefaultMover(commPlatformIdList, scenarioId, versionId);
        return CollUtils.listToMap(platformList, ScenarioPlatform::getPlatformName, ScenarioPlatform::getId);
    }


    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO handlerScenario(Sheet sheet, Long groupId) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        ScenarioAddForm scenarioAddForm = new ScenarioAddForm();
        Row row = sheet.getRow(0);
        String value = ExcelUtil.getStringCellValue(row, 1, evaluator);
        scenarioAddForm.setScenarioName(value);
        scenarioAddForm.setGroupId(groupId);
        scenarioAddForm.setIsCase(0);
        ScenarioInfoVO scenarioInfoVO = saveScenario(scenarioAddForm);

        row = sheet.getRow(1);
        value = ExcelUtil.getStringCellValue(row, 1, evaluator);
        ScenarioSimulationParameterConfig config = new ScenarioSimulationParameterConfig();
        config.setScenarioId(scenarioInfoVO.getId());
        config.setVersionId(scenarioInfoVO.getVersionId());
        JSONObject json = new JSONObject();
        if (StrUtils.isNotBlank(value)) {
            String startDate = DateUtils.format(DateUtils.parse(value), DatePattern.NORM_DATE_PATTERN);
            json.put("startDate", startDate);
        }

        row = sheet.getRow(2);
        value = ExcelUtil.getStringCellValue(row, 1, evaluator);
        if (StrUtils.isNotBlank(value)) {
            json.put("endTime", value);
        }
        config.setGeneralConfig(JSONObject.toJSONString(json));
        scenarioSimulationParameterConfigService.save(config);
        return scenarioInfoVO;
    }

    /**
     * 保存完整想定
     *
     * @param scenarioSaveRequest 想定保存数据
     * @return 想定信息
     */
    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO saveCompleteScenario(GenerateScenarioSaveRequest scenarioSaveRequest) {
        ModelVO modelVO = FeignUtils.invokeAndGetData(innerModelFeign::getModelAll, ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);

        Map<String, Long> platformTypeMap = getPlatformTypeMap(modelVO);
        Map<String, ModelVO.PlatformTypeComponent> componentMap = getComponentMap(modelVO);
        // 1.保存想定
        GenerateScenarioSaveRequest.ScenarioModel scenario = scenarioSaveRequest.getScenario();
        ScenarioInfoVO scenarioInfoVO = saveScenario(scenario);
        Long scenarioId = scenarioInfoVO.getId();
        Long versionId = scenarioInfoVO.getVersionId();

        // 2.保存平台
        List<GenerateScenarioSaveRequest.PlatformModel> platformList = scenarioSaveRequest.getPlatformList();
        savePlatform(platformList, platformTypeMap, componentMap, scenarioId, versionId);

        // 3.保存全局路径规划
        List<GenerateScenarioSaveRequest.RouteModel> routeList = scenarioSaveRequest.getRouteList();
        routePlanService.savePlatformRoutePlan(routeList, null, scenarioId, versionId);

        // 4.保存区域
        List<GenerateScenarioSaveRequest.AreaModel> areaList = scenarioSaveRequest.getAreaList();
        areaPlanService.saveAreaPlan(areaList, scenarioId, versionId);

        // 5.保存环境
        GenerateScenarioSaveRequest.EnvironmentModel environment = scenarioSaveRequest.getEnvironment();
        environmentalService.saveEnvironment(environment, scenarioId, versionId);

        // 6.保存网络
        List<GenerateScenarioSaveRequest.NetworkModel> networkCommList = scenarioSaveRequest.getNetworkCommList();
        Map<String, ScenarioPlatform> platformMap = platformService.selectMapByScenarioId(scenarioId);
        Map<Long, List<ScenarioPlatformComponent>> platformComponentMap = scenarioPlatformComponentService.selectMapByScenarioId(scenarioId);
        scenarioNetworkConfigService.saveNetwork(networkCommList, platformMap, platformComponentMap, scenarioId, versionId);

        // 7.保存指挥链
        List<GenerateScenarioSaveRequest.CommandChainModel> commandChainList = scenarioSaveRequest.getCommandChainList();
        commandChainService.saveCommandChain(commandChainList, platformMap, scenarioId, versionId);

        // 8.保存外部链接（由于外部链接存在指挥链信息，在保存平台与指挥链后在保存外部链接）
        Map<String, ScenarioCommandChain> commandChainMap = commandChainService.selectMapByScenario(scenarioId);
        scenarioPlatformExternalLinkService.savePlatformExternalLink(platformList, platformMap, platformComponentMap, commandChainMap, scenarioId, versionId);

        // 9.保存事件
        GenerateScenarioSaveRequest.EventModel eventModel = scenarioSaveRequest.getEventModel();
        scenarioSimulationParameterConfigService.saveSimulationConfig(eventModel, scenarioId, versionId);

        try {
            generateScriptService.generateScenarioScript(scenarioId);
        } catch (IOException e) {
            throw new ServiceException("生成想定失败");
        }
        return scenarioInfoVO;
    }

    public void savePlatform(List<GenerateScenarioSaveRequest.PlatformModel> platformList, Map<String, Long> platformTypeMap, Map<String, ModelVO.PlatformTypeComponent> componentMap, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(platformList)) {
            return;
        }
        for (GenerateScenarioSaveRequest.PlatformModel platformModel : platformList) {
            // 1.校验平台类型是否存在
            validatePlatformTypeExist(platformTypeMap, platformModel.getPlatformTypeName());
            Long platformTypeId = platformTypeMap.get(platformModel.getPlatformTypeName());

            ScenarioPlatformAddForm addForm = convertPlatformAddForm(platformModel.getPlatformName(),
                    platformModel.getPlatformTypeName(),
                    platformModel.getCamp(),
                    platformModel.getLatitude(),
                    platformModel.getLongitude(),
                    platformModel.getAltitude(),
                    platformModel.getAltitudeUnit(),
                    platformModel.getAltitudeReference(),
                    platformModel.getHeading(),
                    platformModel.getHeadingUnit(),
                    platformModel.getRoll(),
                    platformModel.getRollUnit(),
                    platformModel.getPitch(),
                    platformModel.getPitchUnit(),
                    platformTypeId,
                    scenarioId);
            Long platformId = platformService.saveScenarioPlatform(addForm);

            boolean existMover = getPlatformTypeExistMover(platformTypeId);


            // 保存组件
            List<GenerateScenarioSaveRequest.PlatformComponentModel> platformComponentList = platformModel.getPlatformComponentList();
            scenarioPlatformComponentService.savePlatformComponent(existMover, platformComponentList, componentMap, platformId, scenarioId, versionId);
            Map<String, ScenarioPlatformComponent> platformComponentMap = scenarioPlatformComponentService.selectMapByScenarioIdAndPlatformId(scenarioId, platformId);

            // 保存内部总线
            List<GenerateScenarioSaveRequest.ComponentInternalLinkModel> componentInternalLinkList = platformModel.getComponentInternalLinkList();
            scenarioPlatformInternalLinkService.savePlatformInternalLink(componentInternalLinkList, platformComponentMap, platformId, scenarioId, versionId);

            // 保存路径规划
            List<GenerateScenarioSaveRequest.RouteModel> routeList = platformModel.getRouteList();
            routePlanService.savePlatformRoutePlan(routeList, platformId, scenarioId, versionId);
        }
    }

    private boolean getPlatformTypeExistMover(Long platformTypeId) {
        if (ObjectUtil.isNull(platformTypeId)) {
            return false;
        }
        PlatformTypeInfoVO platformTypeInfo = FeignUtils.invokeAndGetData(() -> platformTypeFeign.getPlatformTypeInfo(platformTypeId), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);

        List<PlatformTypeInfoVO.ComponentInfo> components = platformTypeInfo.getComponents();
        if (CollUtils.isEmpty(components)) {
            return false;
        }
        List<PlatformTypeInfoVO.ComponentInfo> moverComponents = components.stream().filter(item -> ComponentTypeEnum.MOVER.getDestName().equals(item.getModelTypeName())).collect(Collectors.toList());
        return CollUtils.isNotEmpty(moverComponents);
    }

    public static @NotNull ScenarioPlatformAddForm convertPlatformAddForm(
            String platformName,
            String platformTypeName,
            String camp,
            BigDecimal latitude,
            BigDecimal longitude,
            BigDecimal altitude,
            String altitudeUnit,
            String altitudeReference,
            BigDecimal heading,
            String headingUnit,
            BigDecimal roll,
            String rollUnit,
            BigDecimal pitch,
            String pitchUnit,
            Long platformTypeId,
            Long scenarioId) {
        ScenarioPlatformAddForm addForm = new ScenarioPlatformAddForm();
        addForm.setName(platformName);
        addForm.setPlatType(platformTypeName);
        addForm.setPlatformTypeId(platformTypeId);
        addForm.setSide(CampEnum.getCamp(camp));
        addForm.setLatitude(latitude);
        addForm.setLongitude(longitude);
        addForm.setAltitude(altitude);
        addForm.setAltitudeUnit(altitudeUnit);
        addForm.setAltitudeReference(altitudeReference);
        addForm.setHeading(heading);
        addForm.setHeadingUnit(headingUnit);
        addForm.setRoll(roll);
        addForm.setRollUnit(rollUnit);
        addForm.setPitch(pitch);
        addForm.setPitchUnit(pitchUnit);
        addForm.setScenarioId(scenarioId);
        return addForm;
    }

    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO saveScenario(GenerateScenarioSaveRequest.ScenarioModel scenarioModel) {
        ScenarioAddForm scenarioAddForm = BeanUtil.toBean(scenarioModel, ScenarioAddForm.class);
        // 默认想定
        scenarioAddForm.setIsCase(CommConstants.IS_CASE_NO);
        return saveScenario(scenarioAddForm);
    }

    public Map<String, Long> getPlatformTypeMap(ModelVO modelVO) {
        // 1.获取模型库所有模型
        if (ObjectUtil.isNull(modelVO)) {
            return Collections.emptyMap();
        }
        return CollUtils.listToMap(modelVO.getPlatformTypeList(), ModelVO.PlatformType::getName, ModelVO.PlatformType::getId);
    }

    public Map<String, ModelVO.PlatformTypeComponent> getComponentMap(ModelVO modelVO) {
        // 1.获取模型库所有模型
        if (ObjectUtil.isNull(modelVO)) {
            return Collections.emptyMap();
        }
        return CollUtils.listToMap(modelVO.getComponentList(), ModelVO.PlatformTypeComponent::getName);
    }

    private void validatePlatformTypeExist(Map<String, Long> platformTypeMap, String platformTypeName) {
        if (!(COMMON_PLATFORM_TYPE).equals(platformTypeName) && !platformTypeMap.containsKey(platformTypeName)) {
            throw new ServiceException("模型库中不存在此类型:" + platformTypeName + ",请在模型库添加后再次尝试");
        }
    }

    private void updatePlatformIcon(Map<String, Long> platformTypeMap, String platformType, Long scenarioId, Long versionId, ScenarioPlatform scenarioPlatform) {
        // 非通用平台查询模型库
        if (!COMMON_PLATFORM_TYPE.equals(platformType)) {
            Long platformTypeId = platformTypeMap.get(platformType);
            String model3DName = platformService.handlerPlatformType(platformTypeId, scenarioPlatform.getId(), scenarioId, versionId);
            scenarioPlatform.setIcon(model3DName);
            platformService.updateById(scenarioPlatform);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO analysisDocsDIFY(@Valid AnalysisDIFYRequestForm analysisDIFYRequestForm) throws Exception {
        Long userId = LoginUtil.currentUserId();
        String result = httpUtils.invokeHTTPDIFY(analysisDIFYRequestForm.getQuery(), userId);
        if (StrUtils.isEmpty(result)) {
            throw new ServiceException("解析请求失败");
        }
        // 匹配 ```json 开头，``` 结尾的内容
        Pattern pattern = Pattern.compile("```json\\s*(.*?)\\s*```", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(result);

        if (matcher.find()) {
            String json = matcher.group(1).trim();
            GenerateScenarioSaveRequest saveRequest = JSONObject.parseObject(json, GenerateScenarioSaveRequest.class);
            GenerateScenarioSaveRequest.ScenarioModel scenario = saveRequest.getScenario();
            // 获取我的项目组
            if (ObjectUtil.isNull(scenario.getGroupId())) {
                Long groupId = scenarioGroupService.getDefaultGroup(userId);
                scenario.setGroupId(groupId);
            }

            return scenarioAssistant.saveCompleteScenario(saveRequest);
        }
        throw new ServiceException("解析请求失败");
    }

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public void analysisDocsDIFYFlow(@Valid AnalysisDIFYRequestForm analysisDIFYRequestForm,
                                     HttpServletResponse response) {

        HTTPUtils.DifyMode mode = HTTPUtils.DifyMode.REPLAY;

        Long userId = LoginUtil.currentUserId();

        String requestId = null;
        if (mode == HTTPUtils.DifyMode.REPLAY) {
            requestId = "f059275428454db6a1f32baac35ff8b2";
        } else {
            requestId = UUID.randomUUID().toString().replace("-", "");
        }

        ScenarioContextManager.create(requestId);

        try {
            String fullAnswer = httpUtils.invokeDifyChatFlowFinal(
                    analysisDIFYRequestForm.getQuery(),
                    userId,
                    (event, data) -> {
                        try {
                            sendSseEvent(response, event, data);
                        } catch (ClientDisconnectedException e) {
                            throw e;
                        } catch (Exception e) {
                            log.error("异常", e);
                        }
                    },
                    onNodeFinished(userId),
                    requestId,
                    mode
            );

            if (StrUtils.isBlank(fullAnswer)) {
                sendSafe(response, "error", "解析结果为空");
                return;
            }

            // 提取 JSON
            Pattern pattern = Pattern.compile("```json\\s*(.*?)\\s*```", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(fullAnswer);
            if (!matcher.find()) {
                sendSafe(response, "error", "未找到JSON内容");
                return;
            }

            // 解析保存
            String json = matcher.group(1).trim();
            GenerateScenarioSaveRequest saveRequest =
                    JSONObject.parseObject(json, GenerateScenarioSaveRequest.class);

            GenerateScenarioSaveRequest.ScenarioModel scenario = saveRequest.getScenario();

            if (scenario.getGroupId() == null) {
                Long groupId = scenarioGroupService.getDefaultGroup(userId);
                scenario.setGroupId(groupId);
            }

            ScenarioContext scenarioContext = ScenarioContextManager.get(requestId);
            ScenarioInfoVO vo = getInfo(scenarioContext.getScenarioId());
            generateScriptService.generateScenarioScript(scenarioContext.getScenarioId());

            sendSafe(response, "result", JSONObject.toJSONString(vo));
            sendSafe(response, "done", "[DONE]");

        } catch (ClientDisconnectedException e) {
            log.info("客户端主动断开，停止处理");
        } catch (Exception e) {
            log.error("处理异常", e);
            sendSafe(response, "error", "服务异常");
        }
    }

    private void sendSseEvent(HttpServletResponse response, String event, String data) throws IOException {
        try {
            PrintWriter writer = response.getWriter();

            if (writer.checkError()) {
                throw new ClientDisconnectedException();
            }

            sendSseEventRaw(writer, event, data);

            writer.flush();
            response.flushBuffer();

        } catch (ClientDisconnectedException e) {
            throw e;
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("Broken pipe")) {
                throw new ClientDisconnectedException();
            }
            log.debug("SSE发送异常（通常是客户端断开）", e);
        }
    }

    private void sendSafe(HttpServletResponse response, String event, String data) {
        try {
            sendSseEvent(response, event, data);
        } catch (ClientDisconnectedException ignored) {
        } catch (Exception e) {
            log.debug("发送失败", e);
        }
    }

    private void sendSseEventRaw(PrintWriter writer, String event, String data) {
        writer.write("event: " + event + "\n");
        writer.write("data: " + data + "\n\n");
    }

    public BiFunction<String, JsonNode, ScenarioMessageVO> onNodeFinished(Long userId) {
        return (requestId, data) -> {

            ScenarioContext ctx = ScenarioContextManager.get(requestId);
            if (ctx == null) {
                throw new ServiceException("上下文对象为空");
            }

            try {
                return saveScenario(userId, requestId, data);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public ScenarioMessageVO saveScenario(Long userId, String requestId, JsonNode data) throws Exception {
        ScenarioMessageVO messageVO = new ScenarioMessageVO();
        // 1. 上下文对象为空,退出
        ScenarioContext ctx = ScenarioContextManager.get(requestId);
        if (ctx == null) {
            throw new ServiceException("上下文对象为空");
        }

        // 2. 获取想定信息
        JsonNode scenarioJSON = data.path("scenario");
        // 3. 获取环境信息
        JsonNode environmentJSON = data.path("environment");
        // 4. 获取区域信息
        JsonNode areaJSON = data.path("areaList");
        // 5. 获取平台信息
        JsonNode platformJSON = data.path("platformList");
        // 6. 获取指挥链
        JsonNode commandChainJSON = data.path("commandChainList");
        // 7. 获取网络
        JsonNode networkCommJSON = data.path("networkCommList");

        // 8. 保存想定
        saveScenario(scenarioJSON, ctx, messageVO, userId);
        // 9. 保存环境
        saveEnvironment(environmentJSON, ctx, messageVO);
        // 10. 保存区域
        saveArea(areaJSON, ctx, messageVO);
        // 11. 保存平台信息
        savePlatform(platformJSON, ctx, messageVO);
        // 12. 保存指挥链
        saveCommandChain(commandChainJSON, ctx, messageVO);
        // 13. 保存网络
        saveNetwork(networkCommJSON, ctx, messageVO);

        // 14. 返回信息
        return messageVO;
    }

    private void saveNetwork(JsonNode networkCommJSON, ScenarioContext ctx, ScenarioMessageVO messageVO) {
        ctx.validateScenarioInfo();
        if (networkCommJSON.isMissingNode()) {
            return;
        }
        Map<String, ScenarioPlatform> platformMap = getPlatformMap(ctx);
        Map<Long, List<ScenarioPlatformComponent>> platformComponentMap = scenarioPlatformComponentService.selectMapByScenarioId(ctx.getScenarioId());
        List<GenerateScenarioSaveRequest.NetworkModel> networkCommList = JacksonUtil.jsonNodeArrayToList(networkCommJSON, GenerateScenarioSaveRequest.NetworkModel.class);

        scenarioNetworkConfigService.saveNetwork(networkCommList, platformMap, platformComponentMap, ctx.getScenarioId(), ctx.getVersionId());

        messageVO.setMessage(ScenarioCommandEnum.SAVE_NETWORK.getCommand());
    }

    private void saveCommandChain(JsonNode commandChainJSON, ScenarioContext ctx, ScenarioMessageVO messageVO) {
        ctx.validateScenarioInfo();
        if (commandChainJSON.isMissingNode()) {
            return;
        }
        List<GenerateScenarioSaveRequest.CommandChainModel> commandChainList = JacksonUtil.jsonNodeArrayToList(commandChainJSON, GenerateScenarioSaveRequest.CommandChainModel.class);

        Map<String, ScenarioPlatform> platformMap = getPlatformMap(ctx);
        commandChainService.saveCommandChain(commandChainList, platformMap, ctx.getScenarioId(), ctx.getVersionId());

        messageVO.setMessage(ScenarioCommandEnum.SAVE_COMMAND_CHAIN.getCommand());
    }

    private Map<String, ScenarioPlatform> getPlatformMap(ScenarioContext ctx) {
        if (MapUtils.isEmpty(ctx.getPlatformMap())) {
            Map<String, ScenarioPlatform> platformMap = platformService.selectMapByScenarioId(ctx.getScenarioId());
            ctx.setPlatformMap(platformMap);
        }
        return ctx.getPlatformMap();
    }

    private void savePlatform(JsonNode platformJSON, ScenarioContext ctx, ScenarioMessageVO messageVO) {
        ctx.validateScenarioInfo();
        if (platformJSON.isMissingNode()) {
            return;
        }
        List<GenerateScenarioSaveRequest.PlatformModel> platformList = JacksonUtil.jsonNodeArrayToList(platformJSON, GenerateScenarioSaveRequest.PlatformModel.class);

        try {
            scenarioAssistant.savePlatform(platformList, ctx.getScenarioId(), ctx.getVersionId());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        messageVO.setMessage(ScenarioCommandEnum.SAVE_PLATFORM.getCommand());
    }

    private void saveArea(JsonNode areaJSON, ScenarioContext ctx, ScenarioMessageVO messageVO) {
        ctx.validateScenarioInfo();
        if (areaJSON.isMissingNode()) {
            return;
        }
        List<GenerateScenarioSaveRequest.AreaModel> areaList = JacksonUtil.jsonNodeArrayToList(areaJSON, GenerateScenarioSaveRequest.AreaModel.class);
        areaPlanService.saveAreaPlan(areaList, ctx.getScenarioId(), ctx.getVersionId());
        messageVO.setMessage(ScenarioCommandEnum.SAVE_AREA.getCommand());
    }

    private void saveEnvironment(JsonNode environmentJSON, ScenarioContext ctx, ScenarioMessageVO messageVO) {
        ctx.validateScenarioInfo();
        if (environmentJSON.isMissingNode()) {
            return;
        }
        GenerateScenarioSaveRequest.EnvironmentModel environment = objectMapper.convertValue(environmentJSON, GenerateScenarioSaveRequest.EnvironmentModel.class);
        environmentalService.saveEnvironment(environment, ctx.getScenarioId(), ctx.getVersionId());
        messageVO.setMessage(ScenarioCommandEnum.SAVE_ENVIRONMENT.getCommand());
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveScenario(JsonNode scenarioJSON, ScenarioContext ctx, ScenarioMessageVO messageVO, Long userId) throws Exception {

        if (!scenarioJSON.isMissingNode()) {
            GenerateScenarioSaveRequest.ScenarioModel scenario = objectMapper.convertValue(scenarioJSON, GenerateScenarioSaveRequest.ScenarioModel.class);
            Long groupId = scenarioGroupService.getDefaultGroup(userId);
            scenario.setGroupId(groupId);
            ScenarioInfoVO scenarioInfoVO = saveScenario(scenario);
            ctx.setScenarioId(scenarioInfoVO.getId());
            ctx.setVersionId(scenarioInfoVO.getVersionId());
            messageVO.setMessage(ScenarioCommandEnum.SAVE_SCENARIO.getCommand());
            messageVO.setScenarioId(scenarioInfoVO.getId());
            messageVO.setVersionId(scenarioInfoVO.getVersionId());
        }
    }

}

