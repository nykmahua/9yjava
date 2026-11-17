package com.vire.code.scenario.core.utils.scripts;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.entity.vo.ModelLibraryVO;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.utils.*;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformParamVO;
import com.vire.code.scenario.core.enums.ComponentTypeEnum;
import com.vire.code.scenario.core.enums.GeneralSettingFieldEnum;
import com.vire.code.scenario.core.enums.PlatformComponentClassificationEnum;
import com.vire.code.scenario.core.feign.BehaviorFeign;
import com.vire.code.scenario.core.feign.InnerModelFeign;
import com.vire.code.scenario.core.feign.vo.Behavior;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils.*;

/**
 *
 * 想定脚本文件生成工具类
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:06
 */
@Slf4j
@Component(value = "generateScriptV2Utils")
public class GenerateScriptV2Utils {

    private final IScenarioService scenarioService;

    private final IScenarioPlatformService platformService;

    private final IScenarioPlatformComponentService platformComponentService;

    private final IScenarioEnvironmentalService environmentalService;

    private final IScenarioRoutePlanService routePlanService;

    private final IScenarioRouteWayPointService routeWayPointService;

    private final IScenarioAreaPlanService areaPlanService;

    private final IScenarioAreaBoundaryPointService areaBoundaryPointService;

    private final IScenarioCommandChainService chainCommandService;

    private final IScenarioCommandChainPlatformService chainCommandPlatformService;

    private final IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService;

    private final IScenarioTaskAllocationService scenarioTaskAllocationService;

    private final IScenarioPlatformComponentParamService scenarioPlatformComponentParamService;

    private final IScenarioPlatformParamService scenarioPlatformParamService;

    private final IScenarioNetworkConfigService scenarioNetworkConfigService;

    private final IScenarioPlatformInternalLinkService scenarioPlatformInternalLinkService;

    private final IScenarioPlatformExternalLinkService scenarioPlatformExternalLinkService;

    private final BehaviorFeign behaviorFeign;

    private final InnerModelFeign innerModelFeign;

    @Value("${model_library_name}")
    private String modelLibraryName;

    public GenerateScriptV2Utils(IScenarioService scenarioService,
                                 IScenarioPlatformService platformService,
                                 IScenarioPlatformComponentService platformComponentService,
                                 IScenarioEnvironmentalService environmentalService,
                                 IScenarioRoutePlanService routePlanService,
                                 IScenarioRouteWayPointService routeWayPointService,
                                 IScenarioAreaPlanService areaPlanService,
                                 IScenarioAreaBoundaryPointService areaBoundaryPointService,
                                 IScenarioCommandChainService chainCommandService,
                                 IScenarioCommandChainPlatformService chainCommandPlatformService,
                                 IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService,
                                 IScenarioTaskAllocationService scenarioTaskAllocationService, IScenarioNetworkConfigService scenarioNetworkConfigService, IScenarioPlatformInternalLinkService scenarioPlatformInternalLinkService, IScenarioPlatformExternalLinkService scenarioPlatformExternalLinkService,
                                 BehaviorFeign behaviorFeign,
                                 IScenarioPlatformComponentParamService scenarioPlatformComponentParamService,
                                 IScenarioPlatformParamService scenarioPlatformParamService,
                                 InnerModelFeign innerModelFeign) {
        this.scenarioService = scenarioService;
        this.platformService = platformService;
        this.platformComponentService = platformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.routeWayPointService = routeWayPointService;
        this.areaPlanService = areaPlanService;
        this.areaBoundaryPointService = areaBoundaryPointService;
        this.chainCommandService = chainCommandService;
        this.chainCommandPlatformService = chainCommandPlatformService;
        this.scenarioSimulationParameterConfigService = scenarioSimulationParameterConfigService;
        this.scenarioTaskAllocationService = scenarioTaskAllocationService;
        this.scenarioNetworkConfigService = scenarioNetworkConfigService;
        this.scenarioPlatformInternalLinkService = scenarioPlatformInternalLinkService;
        this.scenarioPlatformExternalLinkService = scenarioPlatformExternalLinkService;
        this.behaviorFeign = behaviorFeign;
        this.scenarioPlatformComponentParamService = scenarioPlatformComponentParamService;
        this.scenarioPlatformParamService = scenarioPlatformParamService;
        this.innerModelFeign = innerModelFeign;
    }


    public void generateScenarioScript(Long scenarioId) throws IOException {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("generate-scenario-script");
        log.info("生成想定脚本开始,想定ID:{}", scenarioId);

        List<WSFScript> scriptList = previewScript(scenarioId);

        Path path = generateTempRootPath();
        writeFile(scriptList, path);
        Long fileId = MinioUtil.zipAndUploadScenario(path.toFile(), null, true);
        scenarioService.updateScenario(scenarioId, fileId, STARTUP_FILE_NAME);

        stopWatch.stop();
        log.info("生成想定脚本结束,想定ID:{},耗时:{}秒,保存文件位置:{}", scenarioId, stopWatch.getTotalTimeSeconds(), path.toAbsolutePath());
    }

    private void writeFile(List<WSFScript> scriptList, Path path) throws IOException {
        if (CollUtils.isEmpty(scriptList)) {
            return;
        }
        for (WSFScript wsfScript : scriptList) {
            Boolean directory = wsfScript.getDirectory();
            if (directory) {
                List<WSFScript> children = wsfScript.getChildren();
                Path directoryPath = path.resolve(wsfScript.getFileName());
                writeFile(children, directoryPath);
            } else {
                Path filePath = path.resolve(wsfScript.getFileName());
                ScriptBlockUtils.validatePathExist(filePath);
                Files.write(filePath, wsfScript.getScript().getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
            }
        }
    }

    private Path generateTempRootPath() {
        String tmpDirPath = FileUtil.getTmpDirPath();
        String uuid = UUID.fastUUID().toString(true);
        Path path = Paths.get(tmpDirPath, uuid, "project");
        PathUtil.mkdir(path);
        return path;
    }

    private String generatePlatformTypeScript(List<ScenarioPlatform> scenarioPlatformList, List<String> platformTypeNameList) {
        if (CollUtils.isEmpty(scenarioPlatformList)) {
            return null;
        }
        // 平台使用的平台类型
        List<String> existPlatformTypeNameList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getPlatformType);
        // 计算差集（平台类型不存在的类型）
        Collection<String> subtract = CollUtils.subtract(existPlatformTypeNameList, platformTypeNameList);
        StringBuilder sb = new StringBuilder();
        for (String platformTypeName : subtract) {
            sb.append("platform_type ").append(platformTypeName).append(CommConstants.BLANK_SPACE).append("WSF_PLATFORM").append(System.lineSeparator());
            sb.append("end_platform_type").append(System.lineSeparator()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private void generateModelLibrary(List<WSFScript> wsfScripts) {
        // 调用想定服务获取模型列表
        ModelVO modelVO = FeignUtils.invokeAndGetData(innerModelFeign::getModelAll, ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        if (ObjectUtil.isEmpty(modelVO)) {
            return;
        }
        // 生成默认引用脚本
        generateIncludeLib(wsfScripts);

        // 创建模型库目录
        WSFScript wsfScript = buildDirectoryWSFScript(MODEL_LIBRARY);
        wsfScript.setSort(1);
        wsfScripts.add(wsfScript);

        List<ModelVO.PlatformType> platformTypeList = modelVO.getPlatformTypeList();
        // 获取平台类型里所有组件 ID
        List<Long> componentIdList = platformTypeList.stream()
                .flatMap(platformType -> platformType.getComponents().stream())
                .map(ModelVO.PlatformTypeComponent::getModelComponentId)
                .collect(Collectors.toList());
        List<ModelVO.PlatformTypeComponent> componentList = modelVO.getComponentList();
        Map<Long, String> componentFileNameMap = new HashMap<>();
        // 过滤出未被平台类型引用的组件
        List<ModelVO.PlatformTypeComponent> otherComponent = componentList.stream().filter(item -> !componentIdList.contains(item.getId())).collect(Collectors.toList());
        // 生成平台类型脚本
        StringBuilder sb = generateModelLibraryPlatformType(platformTypeList, wsfScript, componentFileNameMap);
        if (CollUtils.isNotEmpty(otherComponent) && ObjectUtil.isNotNull(sb)) {
            otherComponent.forEach(item -> {
                String fileName = UUID.randomUUID().toString();
                item.setFileName(fileName);
                sb.append("include_once ").append(COMPONENT_PATH).append("/").append(fileName).append(".txt").append(System.lineSeparator());
            });
        }
        // 生成组件脚本
        generateModelLibraryPlatformTypeComponent(componentList, wsfScript, componentFileNameMap);
        if (ObjectUtil.isNotNull(sb)) {
            WSFScript setupWSFScript = buildFileWSFScript(sb.toString(), "setup.txt");
            wsfScript.addChildren(setupWSFScript);
        }
    }

    private void generateModelLibraryPlatformTypeComponent(List<ModelVO.PlatformTypeComponent> componentList, WSFScript wsfScript, Map<Long, String> componentFileNameMap) {
        if (CollUtils.isEmpty(componentList)) {
            return;
        }
        WSFScript childrenWSFScript = buildDirectoryWSFScript(COMPONENT_PATH);
        childrenWSFScript.setSort(1);
        wsfScript.addChildren(childrenWSFScript);

        List<WSFScript> childrenWSFScriptList = new ArrayList<>();
        childrenWSFScript.setChildren(childrenWSFScriptList);

        for (ModelVO.PlatformTypeComponent platformTypeComponent : componentList) {
            // 使用 UUID 作为文件名称避免中文问题
            String fileName = UUID.randomUUID().toString();
            ;
            if (componentFileNameMap.containsKey(platformTypeComponent.getId())) {
                fileName = componentFileNameMap.get(platformTypeComponent.getId());
            } else if (StrUtils.isNotBlank(platformTypeComponent.getFileName())) {
                fileName = platformTypeComponent.getFileName();
            }

            String name = platformTypeComponent.getName();
            String type = platformTypeComponent.getType();
            String template = platformTypeComponent.getTemplate();
            Map<String, String> params = platformTypeComponent.getParams();

            template = StringUtils.replace(template, ScriptBlockUtils.BLOCK_NAME, name);
            template = StringUtils.replace(template, ScriptBlockUtils.BLOCK_TYPE, type);
            template = replaceParams(template, params);

            WSFScript componentWSFScript = buildFileWSFScript(template, fileName + ".txt");
            childrenWSFScriptList.add(componentWSFScript);
        }
    }

    private StringBuilder generateModelLibraryPlatformType(List<ModelVO.PlatformType> platformTypeList, WSFScript wsfScript, Map<Long, String> componentFileNameMap) {
        if (CollUtils.isEmpty(platformTypeList)) {
            return null;
        }
        List<WSFScript> childrenWSFScriptList = new ArrayList<>();

        WSFScript childrenWSFScript = buildDirectoryWSFScript(PLATFORM_PATH);
        childrenWSFScript.setSort(2);
        wsfScript.addChildren(childrenWSFScript);
        childrenWSFScript.setChildren(childrenWSFScriptList);

        StringBuilder setUp = new StringBuilder();
        String script;
        for (ModelVO.PlatformType platformType : platformTypeList) {
            script = platformType.getTemplate();

            String fileName = UUID.fastUUID().toString();
            String name = platformType.getName();
            String type = platformType.getType();

            setUp.append("include_once " + ScriptBlockUtils.PLATFORM_PATH + "/").append(fileName).append(".txt").append(System.lineSeparator());

            script = StringUtils.replace(script, ScriptBlockUtils.BLOCK_NAME, name);
            script = StringUtils.replace(script, ScriptBlockUtils.BLOCK_TYPE, type);
            script = replaceParams(script, platformType.getParams());
            StringBuilder componentScript = new StringBuilder();
            StringBuilder componentInclude = new StringBuilder();
            List<ModelVO.PlatformTypeComponent> components = platformType.getComponents();
            if (CollUtils.isNotEmpty(components)) {
                DSLBlock componentBlock;
                for (ModelVO.PlatformTypeComponent component : components) {
                    String componentFileName = UUID.fastUUID().toString();

                    if (!componentFileNameMap.containsKey(component.getId())) {
                        componentFileNameMap.put(component.getModelComponentId(), componentFileName);
                    } else {
                        componentFileName = componentFileNameMap.get(component.getId());
                    }

                    String componentTypeName = component.getComponentType();
                    String componentName = component.getName();
                    componentBlock = new DSLBlock();
                    componentInclude.append("include_once ").append(COMPONENT_PATH).append("/").append(componentFileName).append(".txt").append(System.lineSeparator());
                    boolean specialComponent = ComponentTypeEnum.MOVER.getDestName().equals(componentTypeName) || ComponentTypeEnum.FUEL.getDestName().equals(componentTypeName);
                    componentBlock.setName(PlatformComponentClassificationEnum.getComponentScriptName(componentTypeName) + (specialComponent ? "" : CommConstants.BLANK_SPACE + component.getCustomName()) + CommConstants.BLANK_SPACE + componentName);

                    List<String> internalLinkComponentNameList = component.getInternalLinkComponentName();
                    if (CollUtils.isNotEmpty(internalLinkComponentNameList)) {
                        for (String internalLinkComponentName : internalLinkComponentNameList) {
                            componentBlock.addField("internal_link", internalLinkComponentName);
                        }
                    }
                    Map<String, String> params = component.getParams();
                    if (MapUtils.isNotEmpty(params)) {
                        String componentParamScript = ScriptUtils.getScript(component.getTemplate(), params.keySet());
                        componentParamScript = replaceParams(componentParamScript, params);
                        componentBlock.addField(componentParamScript);
                    }

                    componentScript.append(componentBlock.format(0)).append(System.lineSeparator());
                }
            }
            script = StringUtils.replace(script, ScriptBlockUtils.BLOCK_COMPONENT, componentScript.toString());
            script = componentInclude + script;
            script = ScriptBlockUtils.insertOtherParam(script, platformType);

            WSFScript platformTypeScript = buildFileWSFScript(script, fileName + ".txt");
            childrenWSFScriptList.add(platformTypeScript);
        }
        return setUp;
    }

    private String replaceParams(String script, Map<String, String> params) {
        if (MapUtils.isEmpty(params)) {
            return script;
        }
        script = ScriptUtils.replaceParams(script, params);
        return script;
    }

    private void generateProcessorScript(Long scenarioId, List<WSFScript> scriptList) {
        List<ScenarioTaskAllocation> scenarioTaskAllocations = scenarioTaskAllocationService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(scenarioTaskAllocations)) {
            return;
        }
        Map<Long, Behavior> behaviorMap = getBehaviorMap(scenarioTaskAllocations);

        StringBuilder sb = new StringBuilder();
        for (Behavior value : behaviorMap.values()) {
            String content = value.getContent();
            if (StrUtils.isBlank(content)) {
                continue;
            }
            sb.append(content).append(System.lineSeparator());
        }
        buildWSFScript(scriptList, sb.toString(), PROCESSOR_PATH, PROCESSOR_FILE_NAME);
    }

    private String generateEventScript(Long scenarioId) {
        ScenarioSimulationParameterConfig simulationParameterConfig = scenarioSimulationParameterConfigService.getByScenarioId(scenarioId);
        if (ObjectUtil.isNull(simulationParameterConfig)) {
            return null;
        }
        String generalConfig = simulationParameterConfig.getGeneralConfig();
        String generalScript = buildGeneralConfigScript(generalConfig);

        StringBuilder sb = new StringBuilder();
        String config = simulationParameterConfig.getConfig();
        if (StrUtils.isNotBlank(config)) {
            JSONObject jsonObject = JSONObject.parse(config);
            DSLBlock block = new DSLBlock();
            block.setName("event_output");
            for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                block.addField(key, value.toString());
            }
            sb.append(block.format(0));
        }
        if (StrUtils.isNotBlank(generalScript)) {
            sb.append(generalScript).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private String buildGeneralConfigScript(String generalConfig) {
        StringBuilder sb = new StringBuilder();
        JSONObject jsonObject = new JSONObject();
        if (StrUtils.isNotBlank(generalConfig)) {
            jsonObject = JSONObject.parse(generalConfig);
        }
        LocalDateTime currentDateTime = LocalDateTime.now();

        String value = GeneralSettingFieldEnum.START_DATE.getValueOrDefault(jsonObject, currentDateTime).toString();
        String[] split = StrUtils.splitValidate(value, "-", 3);
        String month = DateUtils.getMonthDisplayName(Integer.valueOf(split[1]));
        sb.append("start_date").append(CommConstants.BLANK_SPACE).append(month).append(CommConstants.BLANK_SPACE).append(split[2]).append(CommConstants.BLANK_SPACE).append(split[0]).append(System.lineSeparator());

        value = GeneralSettingFieldEnum.START_TIME.getValueOrDefault(jsonObject, currentDateTime).toString();
        sb.append("start_time").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());

        if (jsonObject.containsKey(GeneralSettingFieldEnum.END_TIME.getFieldName())) {
            value = jsonObject.get(GeneralSettingFieldEnum.END_TIME.getFieldName()).toString();
            sb.append("end_time").append(CommConstants.BLANK_SPACE).append(value);

            if (jsonObject.containsKey(GeneralSettingFieldEnum.END_TIME_UNIT.getFieldName())) {
                value = jsonObject.get(GeneralSettingFieldEnum.END_TIME_UNIT.getFieldName()).toString();
                sb.append(CommConstants.BLANK_SPACE).append(value);
            }

            sb.append(System.lineSeparator());
        } else {
            // 不包含默认
            sb.append("end_time ").append(GeneralSettingFieldEnum.END_TIME.getDefaultValue()).append(System.lineSeparator());
        }
        // 启用仿真线程
        if (jsonObject.containsKey(GeneralSettingFieldEnum.MULTI_THREAD.getFieldName())) {
            value = jsonObject.get(GeneralSettingFieldEnum.MULTI_THREAD.getFieldName()).toString();
            if (!Boolean.parseBoolean(value)) {
                return sb.toString();
            }
            sb.append("multi_thread").append(System.lineSeparator());
            // 线程数量
            if (jsonObject.containsKey(GeneralSettingFieldEnum.NUMBER_OF_THREADS.getFieldName())) {
                value = jsonObject.get(GeneralSettingFieldEnum.NUMBER_OF_THREADS.getFieldName()).toString();
                sb.append("number_of_threads").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());
            }
            // 多线程更新时间
            if (jsonObject.containsKey(GeneralSettingFieldEnum.MULTI_THREAD_UPDATE_INTERVAL.getFieldName())) {
                value = jsonObject.get(GeneralSettingFieldEnum.MULTI_THREAD_UPDATE_INTERVAL.getFieldName()).toString();
                sb.append("multi_thread_update_interval").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());
            }
            // 平台更新间隔
            if (jsonObject.containsKey(GeneralSettingFieldEnum.SENSOR_UPDATE_MULTIPLIER.getFieldName())) {
                value = jsonObject.get(GeneralSettingFieldEnum.SENSOR_UPDATE_MULTIPLIER.getFieldName()).toString();
                sb.append("platform_update_multiplier").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());
            }
            // 传感器更新超时时间
            if (jsonObject.containsKey(GeneralSettingFieldEnum.SENSOR_UPDATE_BREAK_TIME.getFieldName())) {
                value = jsonObject.get(GeneralSettingFieldEnum.SENSOR_UPDATE_BREAK_TIME.getFieldName()).toString();
                sb.append("sensor_update_break_time").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());
            }
            // 进程优先级
            if (jsonObject.containsKey(GeneralSettingFieldEnum.PROCESS_PRIORITY.getFieldName())) {
                value = jsonObject.get(GeneralSettingFieldEnum.PROCESS_PRIORITY.getFieldName()).toString();
                sb.append("process_priority").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private String generateEnvironmentalScript(Long scenarioId) {
        ScenarioEnvironmental environmental = environmentalService.getByScenarioId(scenarioId);
        if (ObjectUtil.isNull(environmental)) {
            return null;
        }
        return buildEnvironmentalScript(environmental);
    }

    private void generateAreaPlanScript(Long scenarioId, List<WSFScript> scriptList) {
        List<ScenarioAreaPlan> areaPlanList = areaPlanService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(areaPlanList)) {
            return;
        }
        Map<Long, List<ScenarioAreaBoundaryPoint>> pointMap = areaBoundaryPointService.selectMapByScenarioId(scenarioId);
        String areaPlanScript = buildAreaPlanScript(areaPlanList, pointMap);
        buildWSFScript(scriptList, areaPlanScript, ZONE_PATH, ZONE_FILE_NAME);
    }

    private void generateGlobalRoutePlanScript(Long scenarioId, List<WSFScript> scriptList) {
        List<ScenarioRoutePlan> routePlanList = routePlanService.selectListByScenarioId(scenarioId);
        routePlanList = CollUtils.filterToList(routePlanList, item -> ObjectUtil.isNull(item.getPlatformId()));
        Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        if (CollUtils.isEmpty(routePlanList)) {
            return;
        }
        String routePlanScript = buildGlobalRoutePlanScript(routePlanList, routeWayPointMap);
        buildWSFScript(scriptList, routePlanScript, ROUTE_PATH, ROUTE_FILE_NAME);
    }


    private void buildWSFScript(List<WSFScript> scriptList, String script, String directoryName, String fileName) {
        WSFScript wsfScript = new WSFScript();
        wsfScript.setDirectory(Boolean.TRUE);
        wsfScript.setFileName(directoryName);

        WSFScript childrenWSFScript = new WSFScript();
        childrenWSFScript.setDirectory(Boolean.FALSE);
        childrenWSFScript.setFileName(fileName);
        childrenWSFScript.setScript(script);
        wsfScript.setChildren(Collections.singletonList(childrenWSFScript));
        scriptList.add(wsfScript);
    }

    private WSFScript buildDirectoryWSFScript(String fileName) {
        WSFScript wsfScript = new WSFScript();
        wsfScript.setDirectory(Boolean.TRUE);
        wsfScript.setFileName(fileName);
        return wsfScript;
    }

    private WSFScript buildFileWSFScript(String script, String fileName) {
        WSFScript wsfScript = new WSFScript();
        wsfScript.setDirectory(Boolean.FALSE);
        wsfScript.setFileName(fileName);
        wsfScript.setScript(script);
        return wsfScript;
    }

    private Boolean[] generatePlatformScript(Long scenarioId, List<ScenarioPlatform> scenarioPlatformList, List<WSFScript> scriptList, List<String> moduleNameList) {
        if (CollUtils.isEmpty(scenarioPlatformList)) {
            return new Boolean[]{false, false};
        }
        Boolean[] result = new Boolean[]{false, false};
        List<Long> platformIdList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getId);
        // 平台参数
        Map<Long, List<ScenarioPlatformParamVO>> platformParamMap = scenarioPlatformParamService.selectMapByScenarioIdAndPlatformId(scenarioId, platformIdList, CommConstants.YES);
        // 平台组件 Map
        Map<Long, List<ScenarioPlatformComponent>> platformComponentMap = platformComponentService.selectMapByScenarioId(scenarioId);
        // 平台组件参数
        Map<Long, Map<Long, List<ScenarioPlatformComponentParamVO>>> platformComponentParamMap = scenarioPlatformComponentParamService.selectMapByScenarioIdAndPlatformId(scenarioId, platformIdList);
        // 路径规划 Map
        Map<Long, ScenarioRoutePlan> routePlanMap = routePlanService.selectMapPlatformRoutePlanByScenarioId(scenarioId);
        // 路径规划航点 Map
        Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        // 获取网络配置
        Map<Long, Map<Long, String>> networkConfigMap = scenarioNetworkConfigService.selectMapByScenarioId(scenarioId);
        // 获取内部总线
        Map<Long, Map<Long, String>> internalLinkMap = scenarioPlatformInternalLinkService.selectMapByScenarioId(scenarioId);
        // 获取外部链接
        Map<Long, ScenarioPlatformExternalLinkInfoVO> externalLinkMap = scenarioPlatformExternalLinkService.selectMapByScenarioId(scenarioId);
        // 获取指挥链
        List<ScenarioCommandChain> chainCommandList = chainCommandService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioCommandChain> chainMap = CollUtils.listToMap(chainCommandList, ScenarioCommandChain::getId);
        List<ScenarioCommandChainPlatform> chainCommandPlatformList = chainCommandPlatformService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioCommandChainPlatform> chainPlatformMap = CollUtils.listToMap(chainCommandPlatformList, ScenarioCommandChainPlatform::getPlatformId);
        // 获取任务分配
        List<ScenarioTaskAllocation> scenarioTaskAllocations = scenarioTaskAllocationService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioTaskAllocation> platformAllocationMap = CollUtils.listToMap(scenarioTaskAllocations, ScenarioTaskAllocation::getPlatformId);
        Map<Long, Behavior> behaviorMap = getBehaviorMap(scenarioTaskAllocations);
        String platformScript = ScriptBlockUtils.buildScenarioPlatformScript(scenarioPlatformList, platformParamMap, platformComponentMap, platformComponentParamMap, routePlanMap, routeWayPointMap, chainMap, chainPlatformMap, platformAllocationMap, behaviorMap, networkConfigMap, internalLinkMap, externalLinkMap);
        buildWSFScript(scriptList, platformScript, PLATFORM_PATH, PLATFORM_FILE_NAME);

        // 构建模型库中不存在的平台类型
        List<String> platformTypeList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getPlatformType);
        result[0] = buildModelLibraryNotExistPlatformType(platformTypeList,moduleNameList,scriptList);

        // 构建模型库中不存在的组件类型
        result[1] = buildModelLibraryNotExistComponent(platformComponentMap.values(),moduleNameList,scriptList);
        return result;
    }

    private Boolean buildModelLibraryNotExistComponent(Collection<List<ScenarioPlatformComponent>> values, List<String> moduleNameList, List<WSFScript> scriptList) {
        List<ScenarioPlatformComponent> componentList = new ArrayList<>();
        for (List<ScenarioPlatformComponent> value : values) {
            componentList.addAll(value);
        }

        List<ScenarioPlatformComponent> notExistComponentList = CollUtils.filter(componentList, item -> !moduleNameList.contains(item.getComponentTypeName()));
        if (CollUtils.isEmpty(notExistComponentList)) {
            return false;
        }

        // 去重
        List<ScenarioPlatformComponent> components = new ArrayList<>(notExistComponentList.stream().collect(Collectors.toMap(
                item -> item.getComponentTypeName() + item.getComponentType(),
                Function.identity(),
                (existing, replacement) -> existing
        )).values());

        StringBuilder sb = new StringBuilder();
        DSLBlock block;
        for (ScenarioPlatformComponent component : components) {
            block = new DSLBlock();
            buildDefaultComponent(component, block,sb);
            sb.append(block.format(0)).append(System.lineSeparator());
        }
        buildWSFScript(scriptList, sb.toString(), COMPONENT_PATH, COMPONENT_FILE_NAME);
        return Boolean.TRUE;
    }

    private void buildDefaultComponent(ScenarioPlatformComponent component, DSLBlock block,StringBuilder sb) {
        block.setName(PlatformComponentClassificationEnum.getComponentScriptName(component.getComponentType()) + CommConstants.BLANK_SPACE + component.getComponentName() + CommConstants.BLANK_SPACE + PlatformComponentClassificationEnum.getBaseScript(component.getComponentType()));
        buildComponentDefaultParam(component,block,sb);
    }

    private void buildComponentDefaultParam(ScenarioPlatformComponent component,DSLBlock block,StringBuilder sb) {
        // 传感器
        if (PlatformComponentClassificationEnum.SENSOR.getComponentClassificationName().equals(component.getComponentType())) {
            block.addField("frame_time","1 s");
        }
        // 武器
        if (PlatformComponentClassificationEnum.WEAPON.getComponentClassificationName().equals(component.getComponentType())) {
            buildDefaultWeapon(sb);
            block.addField("launched_platform_type","RED_MR_A2A_RF_MISSILE");
            block.addField("weapon_effects","SIMPLE_EFFECT");
            block.addField("quantity","4");
        }
    }

    private void buildDefaultWeapon(StringBuilder sb) {
        DSLBlock processorBlock = getWeaponPlatformTypeBlock();

        DSLBlock weaponEffectBlock = new DSLBlock();
        weaponEffectBlock.setName("weapon_effects SIMPLE_EFFECT WSF_GRADUATED_LETHALITY");
        weaponEffectBlock.addField("radius_and_pk","100.0 m  0.75");

        sb.append(processorBlock.format(0)).append(System.lineSeparator());
        sb.append(weaponEffectBlock.format(0)).append(System.lineSeparator());
    }

    private static DSLBlock getWeaponPlatformTypeBlock() {
        DSLBlock platformBlock = new DSLBlock();
        platformBlock.setName("platform_type RED_MR_A2A_RF_MISSILE WSF_PLATFORM");
        platformBlock.addField("icon","SA-10_Missile");

        DSLBlock moverBlock = new DSLBlock();
        platformBlock.addSubBlock(moverBlock);
        moverBlock.addField("average_speed","3221.5 kts");
        moverBlock.addField("maximum_lateral_acceleration","20.0 g");
        moverBlock.addField("guidance_mode","lead_pursuit");

        DSLBlock processorBlock = new DSLBlock();
        platformBlock.addSubBlock(processorBlock);
        processorBlock.setName("processor fuse WSF_AIR_TARGET_FUSE");
        processorBlock.addField(" max_time_of_flight_to_detonate","50.29 sec  # 45 nm range");
        return processorBlock;
    }

    private Boolean buildModelLibraryNotExistPlatformType(List<String> platformTypeList, List<String> moduleNameList, List<WSFScript> scriptList) {
        List<String> notExistPlatformTypeList = CollUtils.filter(platformTypeList, item -> !moduleNameList.contains(item));
        if (CollUtils.isEmpty(notExistPlatformTypeList)) {
            return false;
        }
        StringBuilder sb = new StringBuilder();
        DSLBlock block = new DSLBlock();
        for (String platformTypeName : notExistPlatformTypeList) {
            block.setName("platform_type " + platformTypeName + CommConstants.BLANK_SPACE + "WSF_PLATFORM");
            sb.append(block.format(0)).append(System.lineSeparator());
        }
        buildWSFScript(scriptList, sb.toString(), PLATFORM_TYPE_PATH, PLATFORM_TYPE_FILE_NAME);
        return Boolean.TRUE;
    }


    private Map<Long, Behavior> getBehaviorMap(List<ScenarioTaskAllocation> scenarioTaskAllocations) {
        Map<Long, Behavior> resultMap = new HashMap<>();
        if (CollUtils.isEmpty(scenarioTaskAllocations)) {
            return resultMap;
        }
        List<Long> behaviorIdList = CollUtils.mapToList(scenarioTaskAllocations, ScenarioTaskAllocation::getBehaviorId);
        // TODO 临时写为 null，等新版模型管理工具支持添加行为后在进行更改
        resultMap = FeignUtils.invokeAndGetData(() -> behaviorFeign.selectMapByIdList(behaviorIdList), ErrorConstants.BEHAVIOR_FEIGN_ERROR_MESSAGE);
        return resultMap;
    }


    private void generateIncludeLib(List<WSFScript> wsfScripts) {
        String content = "file_path " + ScriptBlockUtils.MODEL_LIBRARY + System.lineSeparator() + "include_once " + ScriptBlockUtils.MODEL_LIBRARY + "/setup.txt";
        WSFScript wsfScript = buildFileWSFScript(content, "include_lib_generated.txt");
        wsfScripts.add(wsfScript);
    }


    public List<WSFScript> previewScript(Long scenarioId) {
        List<ModelLibraryVO> modelLibraryList = getModelLibraryAllModule();
        List<String> moduleNameList = CollUtils.mapToList(modelLibraryList, ModelLibraryVO::getModule);

        List<WSFScript> scriptList = new ArrayList<>();
        // 1.生成平台脚本
        List<ScenarioPlatform> scenarioPlatformList = platformService.selectListByScenarioId(scenarioId);
        // 返回 result 是为了标记是否在 setup 中引用
        Boolean[] result = generatePlatformScript(scenarioId, scenarioPlatformList, scriptList, moduleNameList);
        // 2.生成全局路径规划脚本
        generateGlobalRoutePlanScript(scenarioId, scriptList);
        // 3.生成区域规划脚本
        generateAreaPlanScript(scenarioId, scriptList);
        // 4.生成行为脚本
        generateProcessorScript(scenarioId, scriptList);
        // 7.生成网络配置脚本
        generateNetworkConfigScript(scenarioId, scriptList);
        // 5.生成启动文件脚本
        generateSetUpScript(scenarioId, scriptList, result);
        // 6.生成模型库
//        generateModelLibrary(scriptList);
        // 7.引用模型库
        includeModelLibrary(scenarioPlatformList, scriptList);
        return scriptList;
    }

    private List<ModelLibraryVO> getModelLibraryAllModule() {
        return FeignUtils.invokeAndGetData(() -> innerModelFeign.selectAllModel(modelLibraryName), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
    }

    private void includeModelLibrary(List<ScenarioPlatform> scenarioPlatformList, List<WSFScript> scriptList) {
        generateIncludeLib0(scenarioPlatformList, scriptList);
    }

    private void generateIncludeLib0(List<ScenarioPlatform> scenarioPlatformList, List<WSFScript> scriptList) {
        Set<String> platformTypes = CollUtils.mapToSet(scenarioPlatformList, ScenarioPlatform::getPlatformType);
        if (platformTypes.isEmpty()) {
            return;
        }

        String modelLibraryPath = FeignUtils.invokeAndGetData(() -> innerModelFeign.selectModelLibraryPath(modelLibraryName), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        if (StrUtils.isBlank(modelLibraryPath)) {
            throw new ServiceException("模型库地址获取失败");
        }
        modelLibraryPath = modelLibraryPath.replaceAll("\\\\", "/");

        StringBuilder sb = new StringBuilder();
        sb.append("file_path ").append(modelLibraryPath).append(System.lineSeparator());

        for (String platformType : platformTypes) {
            String path = FeignUtils.invokeAndGetData(() -> innerModelFeign.getModelScriptPath(modelLibraryName, platformType), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
            sb.append("include_once ")
                    .append(modelLibraryPath)
                    .append("/")
                    .append(path)
                    .append("\n");
        }

        WSFScript wsfScript = buildFileWSFScript(sb.toString(), "include_lib_generated.txt");
        scriptList.add(wsfScript);
    }

    private void generateNetworkConfigScript(Long scenarioId, List<WSFScript> scriptList) {
        List<ScenarioNetworkConfig> scenarioNetworkConfigList = scenarioNetworkConfigService.selectListByScenarioId(scenarioId);

        String networkConfigScript = buildNetworkConfigScript(scenarioNetworkConfigList);
        buildWSFScript(scriptList, networkConfigScript, NETWORK, NETWORK_FILE_NAME);
    }

    private String buildNetworkConfigScript(List<ScenarioNetworkConfig> scenarioNetworkConfigList) {
        StringBuilder sb = new StringBuilder();
        DSLBlock block;
        for (ScenarioNetworkConfig scenarioNetworkConfig : scenarioNetworkConfigList) {
            block = new DSLBlock();
            block.setName("network " + scenarioNetworkConfig.getNetworkName() + CommConstants.BLANK_SPACE + scenarioNetworkConfig.getNetworkType());
            sb.append(block.format(0)).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private void generateSetUpScript(Long scenarioId, List<WSFScript> scriptList, Boolean[] result) {
        // 1.生成环境脚本
        String environmentalScript = generateEnvironmentalScript(scenarioId);
        // 2.生成事件脚本
        String eventScript = generateEventScript(scenarioId);

        StringBuilder sb = new StringBuilder(ScriptBlockUtils.SET_UP_MODEL_LIBRARY_INIT_SCRIPT);
        recursionAppendIncludeOnce(scriptList, sb, "include_once ");

        // 平台类型
        if (result[0]) {
            sb.append("include_once " + PLATFORM_PATH + "/" + PLATFORM_FILE_NAME);
        }
        if (result[1]) {
            sb.append("include_once " + COMPONENT_PATH + "/" + COMPONENT_FILE_NAME);
        }
        sb.append(ScriptBlockUtils.START_FILE_CONTENT).append(System.lineSeparator());

        // 事件
        if (StrUtils.isNotBlank(eventScript)) {
            sb.append(eventScript);
        } else {
            // 事件为空时默认添加仿真时长
            sb.append("end_time ").append(GeneralSettingFieldEnum.END_TIME.getDefaultValue()).append(System.lineSeparator());
        }

        // 环境
        if (StrUtils.isNotBlank(environmentalScript)) {
            sb.append(environmentalScript);
        }
        WSFScript wsfScript = buildFileWSFScript(sb.toString(), STARTUP_FILE_NAME);
        scriptList.add(wsfScript);
    }

    private void recursionAppendIncludeOnce(List<WSFScript> scriptList, StringBuilder sb, String includePrefix) {
        if (CollUtils.isEmpty(scriptList)) {
            return;
        }
        for (WSFScript wsfScript : scriptList) {
            Boolean directory = wsfScript.getDirectory();
            // 目录递归
            if (directory) {
                List<WSFScript> children = wsfScript.getChildren();
                recursionAppendIncludeOnce(children, sb, includePrefix + wsfScript.getFileName() + "/");
            } else {
                sb.append(includePrefix).append(wsfScript.getFileName()).append(System.lineSeparator());
            }
        }
    }
}
