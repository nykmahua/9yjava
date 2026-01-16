package com.vire.code.scenario.core.utils.scripts;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.MinioUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.constans.ErrorConstants;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformParamVO;
import com.vire.code.scenario.core.enums.ComponentTypeEnum;
import com.vire.code.scenario.core.enums.GeneralSettingFieldEnum;
import com.vire.code.scenario.core.enums.PlatformComponentClassificationEnum;
import com.vire.code.scenario.core.feign.BehaviorFeign;
import com.vire.code.scenario.core.feign.InnerModelFeign;
import com.vire.code.scenario.core.feign.PlatformTypeFeign;
import com.vire.code.scenario.core.feign.ScenarioFeign;
import com.vire.code.scenario.core.feign.vo.Behavior;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;

import static com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils.COMPONENT_PATH;

/**
 *
 * 想定脚本文件生成工具类
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:06
 */
@Slf4j
@Component
public class GenerateScriptUtils {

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

    private final BehaviorFeign behaviorFeign;

    private final PlatformTypeFeign platformTypeFeign;

    private final InnerModelFeign innerModelFeign;

    @Resource
    private ScenarioFeign scenarioFeign;

    @Value("${init_script_dir:}")
    private String initScriptDir;

    public GenerateScriptUtils(IScenarioService scenarioService, IScenarioPlatformService platformService, IScenarioPlatformComponentService platformComponentService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioRouteWayPointService routeWayPointService, IScenarioAreaPlanService areaPlanService, IScenarioAreaBoundaryPointService areaBoundaryPointService, IScenarioCommandChainService chainCommandService, IScenarioCommandChainPlatformService chainCommandPlatformService, IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService, IScenarioTaskAllocationService scenarioTaskAllocationService, BehaviorFeign behaviorFeign, PlatformTypeFeign platformTypeFeign, IScenarioPlatformComponentParamService scenarioPlatformComponentParamService, IScenarioPlatformParamService scenarioPlatformParamService, InnerModelFeign innerModelFeign) {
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
        this.behaviorFeign = behaviorFeign;
        this.platformTypeFeign = platformTypeFeign;
        this.scenarioPlatformComponentParamService = scenarioPlatformComponentParamService;
        this.scenarioPlatformParamService = scenarioPlatformParamService;
        this.innerModelFeign = innerModelFeign;
    }


    public void generateScenarioScript(Long scenarioId) throws IOException {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("generate-scenario-script");
        log.info("生成想定脚本开始,想定ID:{}",scenarioId);
        String tmpDirPath = FileUtil.getTmpDirPath();
        String uuid = UUID.fastUUID().toString(true);
        Path path = Paths.get(tmpDirPath,uuid, "project");
        PathUtil.mkdir(path);

        // 1.生成平台脚本
        List<ScenarioPlatform> scenarioPlatformList = platformService.selectListByScenarioId(scenarioId);
        String platformScript = generatePlatformScript(scenarioId,scenarioPlatformList);
        // 2.生成全局路径规划脚本
        String routePlanScript = generateGlobalRoutePlanScript(scenarioId);
        // 3.生成区域规划脚本
        String areaPlanScript = generateAreaPlanScript(scenarioId);
        // 4.生成环境脚本
        String environmentalScript = generateEnvironmentalScript(scenarioId);
        // 5.生成事件脚本
        String eventScript = generateEventScript(scenarioId);
        // 6.生成行为脚本
        String processorScript = generateProcessorScript(scenarioId);
        // 7.生成模型库
        generateModelLibrary(path);
        // 8.处理模型库中不存在的平台类型
//        String platformTypeScript = generatePlatformTypeScript(scenarioPlatformList,platformTypeNameList);

        StringBuilder sb = new StringBuilder(ScriptBlockUtils.SET_UP_MODEL_LIBRARY_INIT_SCRIPT);
        writeFile(sb,path,ScriptBlockUtils.PLATFORM_PATH, ScriptBlockUtils.PLATFORM_FILE_NAME,platformScript);
        writeFile(sb,path,ScriptBlockUtils.ROUTE_PATH, ScriptBlockUtils.ROUTE_FILE_NAME,routePlanScript);
        writeFile(sb,path,ScriptBlockUtils.ZONE_PATH, ScriptBlockUtils.ZONE_FILE_NAME,areaPlanScript);
        writeFile(sb,path,ScriptBlockUtils.PROCESSOR_PATH, ScriptBlockUtils.PROCESSOR_FILE_NAME,processorScript);
//        writeFile(sb,path,ScriptBlockUtils.PLATFORM_TYPE_PATH, ScriptBlockUtils.PLATFORM_TYPE_FILE_NAME,platformTypeScript);

        sb.append(ScriptBlockUtils.START_FILE_CONTENT).append(System.lineSeparator());

        // 事件
        if (StrUtils.isNotBlank(eventScript)) {
            sb.append(eventScript);
        } else {
            // 事件为空时默认添加仿真时长
            sb.append("end_time 1 h").append(System.lineSeparator());
        }

        // 环境
        if (StrUtils.isNotBlank(environmentalScript)) {
            sb.append(environmentalScript);
        }

        String startUp = "startup.txt";
        Path startupFile = path.resolve(startUp);
        Files.write(startupFile,sb.toString().getBytes(StandardCharsets.UTF_8));

        Long fileId = MinioUtil.zipAndUploadScenarioIgnoreLib(path.toFile(), null, true);
        scenarioService.updateScenario(scenarioId,fileId,startUp);
        stopWatch.stop();
        log.info("生成想定脚本结束,想定ID:{},耗时:{}秒,保存文件位置:{}",scenarioId,stopWatch.getTotalTimeSeconds(),tmpDirPath + "/" + uuid);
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

    private List<String> generateModelLibrary(Path rootPath) throws IOException {
        // 调用想定服务获取模型列表
        ModelVO modelVO = FeignUtils.invokeAndGetData(innerModelFeign::getModelAll, ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        if (ObjectUtil.isEmpty(modelVO)) {
            return null;
        }
        // 生成默认引用脚本
        generateIncludeLib(rootPath);

        // 创建模型库目录
        Path modelLibraryPath = rootPath.resolve(ScriptBlockUtils.MODEL_LIBRARY);
        PathUtil.mkdir(modelLibraryPath);

        List<ModelVO.PlatformType> platformTypeList = modelVO.getPlatformTypeList();
        // 获取平台类型里所有组件 ID
        List<Long> componentIdList = platformTypeList.stream()
                .flatMap(platformType -> platformType.getComponents().stream())
                .map(ModelVO.PlatformTypeComponent::getId)
                .collect(Collectors.toList());
        List<ModelVO.PlatformTypeComponent> componentList = modelVO.getComponentList();
        // 过滤出未被平台类型引用的组件
        List<ModelVO.PlatformTypeComponent> otherComponent = componentList.stream().filter(item -> !componentIdList.contains(item.getId())).collect(Collectors.toList());
        // 生成平台类型脚本
        StringBuilder sb = generateModelLibraryPlatformType(platformTypeList, componentList, modelLibraryPath);
        if (CollUtils.isNotEmpty(otherComponent) && ObjectUtil.isNotNull(sb)) {
            otherComponent.forEach(item -> {
                sb.append("include_once ").append(COMPONENT_PATH).append("/").append(item.getName()).append(".txt").append(System.lineSeparator());
            });
        }
        // 生成组件脚本
        generateModelLibraryPlatformTypeComponent(componentList,modelLibraryPath);
        if (ObjectUtil.isNotNull(sb)) {
            Path setUpFile = modelLibraryPath.resolve("setup.txt");
            Files.write(setUpFile,sb.toString().getBytes(StandardCharsets.UTF_8),StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
        }
        return CollUtils.mapToList(platformTypeList,ModelVO.PlatformType::getName);
    }

    private void generateModelLibraryPlatformTypeComponent(List<ModelVO.PlatformTypeComponent> componentList,Path modelLibraryPath) throws IOException {
        if (CollUtils.isEmpty(componentList)) {
            return;
        }
        Path componentPath = modelLibraryPath.resolve(COMPONENT_PATH);
        PathUtil.mkdir(componentPath);
        for (ModelVO.PlatformTypeComponent platformTypeComponent : componentList) {
            String name = platformTypeComponent.getName();
            Path componentFileName = componentPath.resolve(name + ".txt");

            String type = platformTypeComponent.getType();
            String template = platformTypeComponent.getTemplate();
            Map<String, String> params = platformTypeComponent.getParams();

            template = StringUtils.replace(template, ScriptBlockUtils.BLOCK_NAME, name);
            template = StringUtils.replace(template, ScriptBlockUtils.BLOCK_TYPE, type);
            template = replaceParams(template,params);

            Files.write(componentFileName,template.getBytes(StandardCharsets.UTF_8),StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
        }
    }

    private StringBuilder generateModelLibraryPlatformType(List<ModelVO.PlatformType> platformTypeList,List<ModelVO.PlatformTypeComponent> componentList,Path modelLibraryPath) throws IOException {
        if (CollUtils.isEmpty(platformTypeList)) {
            return null;
        }

        Path platformPath = modelLibraryPath.resolve(ScriptBlockUtils.PLATFORM_PATH);
        PathUtil.mkdir(platformPath);

        StringBuilder setUp = new StringBuilder();
        String script;
        for (ModelVO.PlatformType platformType : platformTypeList) {
            script = platformType.getTemplate();
            String name = platformType.getName();
            String type = platformType.getType();

            Path platformTypeFileName = platformPath.resolve(name + ".txt");
            setUp.append("include_once " + ScriptBlockUtils.PLATFORM_PATH + "/").append(name).append(".txt").append(System.lineSeparator());

            script = StringUtils.replace(script, ScriptBlockUtils.BLOCK_NAME, name);
            script = StringUtils.replace(script, ScriptBlockUtils.BLOCK_TYPE, type);
            script = replaceParams(script,platformType.getParams());
            StringBuilder componentScript = new StringBuilder();
            StringBuilder componentInclude = new StringBuilder();
            List<ModelVO.PlatformTypeComponent> components = platformType.getComponents();
            if (CollUtils.isNotEmpty(components)) {
                DSLBlock componentBlock;
                for (ModelVO.PlatformTypeComponent component : components) {
                    String componentTypeName = component.getComponentType();
                    String componentName = component.getName();
                    componentBlock = new DSLBlock();
                    componentInclude.append("include_once ").append(COMPONENT_PATH).append("/").append(componentName).append(".txt").append(System.lineSeparator());
                    boolean specialComponent = ComponentTypeEnum.MOVER.getDestName().equals(componentTypeName) || ComponentTypeEnum.FUEL.getDestName().equals(componentTypeName);
                    componentBlock.setName(PlatformComponentClassificationEnum.getComponentScriptName(componentTypeName) + (specialComponent ? "" : CommConstants.BLANK_SPACE + component.getCustomName()) + CommConstants.BLANK_SPACE + componentName);


                    // TODO 临时处理、目前新版无内部总线功能，后续此代码删除
                    if (component.getName().equals("AN_APY-9")) {
                        componentBlock.addField("off");
                        componentBlock.addField("maximum_range","120 km");
                        componentBlock.addField("ignore_same_side");
                        componentBlock.addField("internal_link","track_proc");
                        componentBlock.addField("slew_mode","both");
                        componentBlock.addField("azimuth_field_of_view","-70 deg 70 deg");
                        componentBlock.addField("elevation_field_of_view","-70 deg 70 deg");
                    }

                    componentScript.append(componentBlock.format(0)).append(System.lineSeparator());
                }
            }
            script = StringUtils.replace(script, ScriptBlockUtils.BLOCK_COMPONENT, componentScript.toString());
            script = componentInclude + script;
            script = ScriptBlockUtils.insertOtherParam(script,platformType);
            Files.write(platformTypeFileName,script.getBytes(StandardCharsets.UTF_8),StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
        }
        return setUp;
    }

    private String getCustomComponentName(Set<String> componentNameSet, String componentName,int index) {
        String customComponentName = componentName + CommConstants.LINE + index;
        if (componentNameSet.contains(customComponentName)) {
            return getCustomComponentName(componentNameSet, componentName, index + 1);
        } else {
            componentNameSet.add(customComponentName);
            return customComponentName;
        }
    }

    private String replaceParams(String script,Map<String,String> params) {
        if (MapUtils.isEmpty(params)) {
            return script;
        }
        script = ScriptBlockUtils.replaceParams(script,params);
//        for (String paramName : params.keySet()) {
//            String value = params.get(paramName);
//            String paramValue = ScriptBlockUtils.convertValue(value, paramName);
//            script = script.replaceAll("\\$" + paramName + ".*?\\$", paramValue);
//        }
        return script;
    }

    private void writeFile(StringBuilder sb,Path rootPath,String filePath,String fileName,String script) throws IOException {
        if (StrUtils.isBlank(script)) {
            return;
        }
        sb.append("include_once ").append(filePath).append("/").append(fileName).append(System.lineSeparator());
        Path childrenPath = rootPath.resolve(filePath);
        PathUtil.mkdir(childrenPath);
        Path file = childrenPath.resolve(fileName);
        Files.write(file,script.getBytes(StandardCharsets.UTF_8));
    }

    private String generateProcessorScript(Long scenarioId) {
        List<ScenarioTaskAllocation> scenarioTaskAllocations = scenarioTaskAllocationService.selectListByScenarioId(scenarioId);
        Map<Long, Behavior> behaviorMap = getBehaviorMap(scenarioTaskAllocations);

        StringBuilder sb = new StringBuilder();
        for (Behavior value : behaviorMap.values()) {
            String content = value.getContent();
            if (StrUtils.isBlank(content)) {
                continue;
            }
            sb.append(content).append(System.lineSeparator());
        }
        return sb.toString();
    }


    private String initFiles() {
        String tmpDirPath = new File(FileUtil.getTmpDirPath(), UUID.fastUUID().toString(true)).getAbsolutePath();
        File projectDir = new File(tmpDirPath, "project");
        String fileContent = CommonUtil.readResourceFile("scenario/template/startup.tpl");
        try {
            fileContent = addExtraScripts(projectDir, fileContent);
            return fileContent;
        } catch (IOException e) {
            throw new ServiceException("新增额外脚本失败");
        }
    }

    private String addExtraScripts(File scenarioDir, String startupFile) throws IOException {
        File scenarioInitScriptDir = scenarioDir.toPath().resolve("init_scripts").toFile();
        FileUtils.forceMkdirParent(scenarioInitScriptDir);

        Path scriptDir = new File(this.initScriptDir).toPath();
        if (!scriptDir.toFile().exists()) {
            log.info("初始脚本目录 {} 不存在,已跳过", scriptDir.toAbsolutePath());
            return startupFile;
        }

        StringBuilder sb = new StringBuilder();
        Files.walkFileTree(scriptDir, new SimpleFileVisitor<Path>() {
            @Override
            public @NotNull FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                FileUtils.copyFileToDirectory(file.toFile(), scenarioInitScriptDir);
                String scriptPath = scriptDir.relativize(file).toString();
                scriptPath = scriptPath.replace("\\", "/");
                sb.append("include_once ").append("init_scripts/").append(scriptPath).append("\n");
                return FileVisitResult.CONTINUE;
            }
        });

        return sb + startupFile;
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
                block.addField(key,value.toString());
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
        if (StrUtils.isBlank(generalConfig)) {
            sb.append("end_time 1 h");
            return sb.toString();
        }
        JSONObject jsonObject = JSONObject.parse(generalConfig);

        String value;
        if (jsonObject.containsKey(GeneralSettingFieldEnum.START_DATE.getFieldName())) {
            value = jsonObject.get(GeneralSettingFieldEnum.START_DATE.getFieldName()).toString();
            String[] split = StrUtils.splitValidate(value, "-", 3);
            String month = DateUtils.getMonthDisplayName(Integer.valueOf(split[1]));
            sb.append("start_date").append(CommConstants.BLANK_SPACE).append(month).append(CommConstants.BLANK_SPACE).append(split[2]).append(CommConstants.BLANK_SPACE).append(split[0]).append(System.lineSeparator());
        }

        if (jsonObject.containsKey(GeneralSettingFieldEnum.START_TIME.getFieldName())) {
            value = jsonObject.get(GeneralSettingFieldEnum.START_TIME.getFieldName()).toString();
            sb.append("start_time").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());
        }

        if (jsonObject.containsKey(GeneralSettingFieldEnum.END_TIME.getFieldName())) {
            value = jsonObject.get(GeneralSettingFieldEnum.END_TIME.getFieldName()).toString();
            sb.append("end_time").append(CommConstants.BLANK_SPACE).append(value).append(System.lineSeparator());
        } else {
            // 不包含默认
            sb.append("end_time 1 h");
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
        return ScriptBlockUtils.buildEnvironmentalScript(environmental);
    }

    private String generateAreaPlanScript(Long scenarioId) {
        List<ScenarioAreaPlan> areaPlanList = areaPlanService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(areaPlanList)) {
            return null;
        }
        Map<Long,List<ScenarioAreaBoundaryPoint>> pointMap = areaBoundaryPointService.selectMapByScenarioId(scenarioId);
        return ScriptBlockUtils.buildAreaPlanScript(areaPlanList,pointMap);
    }

    private String generateGlobalRoutePlanScript(Long scenarioId) {
        List<ScenarioRoutePlan> routePlanList = routePlanService.selectListByScenarioId(scenarioId);
        routePlanList = CollUtils.filterToList(routePlanList,item -> ObjectUtil.isNull(item.getPlatformId()));
        Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        if (CollUtils.isEmpty(routePlanList)) {
            return null;
        }
        return ScriptBlockUtils.buildGlobalRoutePlanScript(routePlanList,routeWayPointMap);
    }

    private String generatePlatformScript(Long scenarioId,List<ScenarioPlatform> scenarioPlatformList) {
        if (CollUtils.isEmpty(scenarioPlatformList)) {
            return null;
        }
        List<Long> platformIdList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getId);
        // 平台参数
        Map<Long, List<ScenarioPlatformParamVO>> platformParamMap = scenarioPlatformParamService.selectMapByScenarioIdAndPlatformId(scenarioId, platformIdList,CommConstants.YES);
        // 平台组件 Map
        Map<Long, List<ScenarioPlatformComponent>> platformComponentMap = platformComponentService.selectMapByScenarioId(scenarioId);
        // 平台组件参数
        Map<Long, Map<Long, List<ScenarioPlatformComponentParamVO>>> platformComponentParamMap = scenarioPlatformComponentParamService.selectMapByScenarioIdAndPlatformId(scenarioId, platformIdList);
        // 路径规划 Map
        Map<Long, ScenarioRoutePlan> routePlanMap = routePlanService.selectMapPlatformRoutePlanByScenarioId(scenarioId);
        // 路径规划航点 Map
        Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        // 获取指挥链
        List<ScenarioCommandChain> chainCommandList = chainCommandService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioCommandChain> chainMap = CollUtils.listToMap(chainCommandList, ScenarioCommandChain::getId);
        List<ScenarioCommandChainPlatform> chainCommandPlatformList = chainCommandPlatformService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioCommandChainPlatform> chainPlatformMap = CollUtils.listToMap(chainCommandPlatformList, ScenarioCommandChainPlatform::getPlatformId);
        // 获取任务分配
        List<ScenarioTaskAllocation> scenarioTaskAllocations = scenarioTaskAllocationService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioTaskAllocation> platformAllocationMap = CollUtils.listToMap(scenarioTaskAllocations, ScenarioTaskAllocation::getPlatformId);
        Map<Long, Behavior> behaviorMap = getBehaviorMap(scenarioTaskAllocations);
        return ScriptBlockUtils.buildScenarioPlatformScript(scenarioPlatformList,platformParamMap, platformComponentMap,platformComponentParamMap,routePlanMap,routeWayPointMap, chainMap,chainPlatformMap,platformAllocationMap,behaviorMap);
    }

    private Map<Long,Behavior> getBehaviorMap(List<ScenarioTaskAllocation> scenarioTaskAllocations) {
        Map<Long,Behavior> resultMap = new HashMap<>();
        if (CollUtils.isEmpty(scenarioTaskAllocations)) {
            return resultMap;
        }
        List<Long> behaviorIdList = CollUtils.mapToList(scenarioTaskAllocations, ScenarioTaskAllocation::getBehaviorId);
        // TODO 临时写为 null，等新版模型管理工具支持添加行为后在进行更改
        resultMap = FeignUtils.invokeAndGetData(() -> behaviorFeign.selectMapByIdList(new ArrayList<>()), ErrorConstants.BEHAVIOR_FEIGN_ERROR_MESSAGE);
        return resultMap;
    }


    private void generateIncludeLib(Path rootPath) throws IOException {
        Path resolve = rootPath.resolve("include_lib_generated.txt");
        String content = "file_path " + ScriptBlockUtils.MODEL_LIBRARY + System.lineSeparator() + "include_once " + ScriptBlockUtils.MODEL_LIBRARY + "/setup.txt";
        Files.write(resolve,content.getBytes(StandardCharsets.UTF_8),StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
    }

    private void generateStartUp(Path rootPath) {

    }
}
