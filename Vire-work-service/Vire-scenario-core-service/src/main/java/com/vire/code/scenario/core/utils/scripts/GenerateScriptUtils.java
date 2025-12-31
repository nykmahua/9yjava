package com.vire.code.scenario.core.utils.scripts;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.MinioUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.enums.GeneralSettingFieldEnum;
import com.vire.code.scenario.core.feign.ScenarioFeign;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.DateUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.ZipUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipOutputStream;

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

    @Resource
    private ScenarioFeign scenarioFeign;

    @Value("${init_script_dir:}")
    private String initScriptDir;

    public GenerateScriptUtils(IScenarioPlatformService platformService, IScenarioPlatformComponentService platformComponentService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioRouteWayPointService routeWayPointService, IScenarioAreaPlanService areaPlanService, IScenarioAreaBoundaryPointService areaBoundaryPointService, IScenarioCommandChainService chainCommandService, IScenarioCommandChainPlatformService chainCommandPlatformService, IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService) {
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
    }


    public void generateScenarioScript(Long scenarioId) throws IOException {
        Path path = Paths.get(FileUtil.getTmpDirPath(),UUID.fastUUID().toString(true), "project");
        PathUtil.mkdir(path);
        // 1.生成平台脚本
        String platformScript = generatePlatformScript(scenarioId);
        // 2.生成全局路径规划脚本
        String routePlanScript = generateGlobalRoutePlanScript(scenarioId);
        // 3.生成区域规划脚本
        String areaPlanScript = generateAreaPlanScript(scenarioId);
        // 4.生成环境脚本
        String environmentalScript = generateEnvironmentalScript(scenarioId);
        // 5.生成事件脚本
        String eventScript = generateEventScript(scenarioId);

        String startUpFile = initFiles();
        StringBuilder sb = new StringBuilder();

        if (StrUtils.isNotBlank(platformScript)) {
            sb.append("include_once ").append(ScriptBlockUtils.PLATFORM_PATH + "/" + ScriptBlockUtils.PLATFORM_FILE_NAME).append(System.lineSeparator());
            Path platformPath = path.resolve(ScriptBlockUtils.PLATFORM_PATH);
            PathUtil.mkdir(platformPath);
            Path platformFile = platformPath.resolve(ScriptBlockUtils.PLATFORM_FILE_NAME);
            Files.write(platformFile,platformScript.getBytes(StandardCharsets.UTF_8));
        }

        if (StrUtils.isNotBlank(routePlanScript)) {
            sb.append("include_once ").append(ScriptBlockUtils.ROUTE_PATH + "/" + ScriptBlockUtils.ROUTE_FILE_NAME).append(System.lineSeparator());
            Path routePath = path.resolve(ScriptBlockUtils.ROUTE_PATH);
            PathUtil.mkdir(routePath);
            Path routeFile = routePath.resolve(ScriptBlockUtils.ROUTE_FILE_NAME);
            Files.write(routeFile,routePlanScript.getBytes(StandardCharsets.UTF_8));
        }

        if (StrUtils.isNotBlank(areaPlanScript)) {
            sb.append("include_once ").append(ScriptBlockUtils.ZONE_PATH + "/" + ScriptBlockUtils.ZONE_FILE_NAME).append(System.lineSeparator());
            Path zonePath = path.resolve(ScriptBlockUtils.ZONE_PATH);
            PathUtil.mkdir(zonePath);
            Path zoneFile = zonePath.resolve(ScriptBlockUtils.ZONE_FILE_NAME);
            Files.write(zoneFile,areaPlanScript.getBytes(StandardCharsets.UTF_8));
        }

        sb.append(startUpFile).append(System.lineSeparator());

        if (StrUtils.isNotBlank(environmentalScript)) {
            sb.append(environmentalScript);
        }

        if (StrUtils.isNotBlank(eventScript)) {
            sb.append(eventScript);
        }

        Path startupFile = path.resolve("startup.txt");
        Files.write(startupFile,sb.toString().getBytes(StandardCharsets.UTF_8));

        FileUtils.copyDirectory(path.toFile(),new File("E:\\xk_work\\file_export"));

        Long fileId = MinioUtil.zipAndUploadScenarioIgnoreLib(path.toFile(), null, true);
        scenarioFeign.updateScenario(scenarioId,fileId);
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
            sb.append(generalScript);
        }
        return sb.toString();
    }

    private String buildGeneralConfigScript(String generalConfig) {
        StringBuilder sb = new StringBuilder();
        if (StrUtils.isBlank(generalConfig)) {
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

        // TODO 仿真时长 end_time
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

    private String generatePlatformScript(Long scenarioId) {
        List<ScenarioPlatform> scenarioPlatformList = platformService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(scenarioPlatformList)) {
            return null;
        }
        // 平台组件 Map
        Map<Long, List<ScenarioPlatformComponent>> platformComponentMap = platformComponentService.selectMapByScenarioId(scenarioId);
        // 路径规划 Map
        Map<Long, ScenarioRoutePlan> routePlanMap = routePlanService.selectMapPlatformRoutePlanByScenarioId(scenarioId);
        // 路径规划航点 Map
        Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        // 获取指挥链
        List<ScenarioCommandChain> chainCommandList = chainCommandService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioCommandChain> chainMap = CollUtils.listToMap(chainCommandList, ScenarioCommandChain::getId);
        List<ScenarioCommandChainPlatform> chainCommandPlatformList = chainCommandPlatformService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioCommandChainPlatform> chainPlatformMap = CollUtils.listToMap(chainCommandPlatformList, ScenarioCommandChainPlatform::getPlatformId);
        return ScriptBlockUtils.buildScenarioPlatformScript(scenarioPlatformList, platformComponentMap,routePlanMap,routeWayPointMap, chainMap,chainPlatformMap);
    }
}
