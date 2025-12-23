package com.vire.code.scenario.core.utils.scripts;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.MinioUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.feign.ScenarioFeign;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.ZipUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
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

    private final IEnvironmentalService environmentalService;

    private final IRoutePlanService routePlanService;

    private final IRouteWayPointService routeWayPointService;

    private final IAreaPlanService areaPlanService;

    private final IAreaBoundaryPointService areaBoundaryPointService;

    private final IChainCommandService chainCommandService;

    private final IChainCommandPlatformService chainCommandPlatformService;

    private final ScenarioFeign scenarioFeign;

    @Value("${init_script_dir:}")
    private String initScriptDir;

    public GenerateScriptUtils(IScenarioPlatformService platformService, IScenarioPlatformComponentService platformComponentService, IEnvironmentalService environmentalService, IRoutePlanService routePlanService, IRouteWayPointService routeWayPointService, IAreaPlanService areaPlanService, IAreaBoundaryPointService areaBoundaryPointService, IChainCommandService chainCommandService, IChainCommandPlatformService chainCommandPlatformService, ScenarioFeign scenarioFeign) {
        this.platformService = platformService;
        this.platformComponentService = platformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.routeWayPointService = routeWayPointService;
        this.areaPlanService = areaPlanService;
        this.areaBoundaryPointService = areaBoundaryPointService;
        this.chainCommandService = chainCommandService;
        this.chainCommandPlatformService = chainCommandPlatformService;
        this.scenarioFeign = scenarioFeign;
    }


    public void generateScenarioScript(Long scenarioId) {
        File file = new File(FileUtil.getTmpDirPath(), UUID.fastUUID().toString(true) + ".zip");
        // 1.生成平台脚本
        String platformScript = generatePlatformScript(scenarioId);
        // 2.生成全局路径规划脚本
        String routePlanScript = generateGlobalRoutePlanScript(scenarioId);
        // 3.生成区域规划脚本
        String areaPlanScript = generateAreaPlanScript(scenarioId);
        // 4.生成环境脚本
        String environmentalScript = generateEnvironmentalScript(scenarioId);


        String startUpFile = initFiles();
        StringBuilder sb = new StringBuilder();
        try(ZipOutputStream zos = new ZipOutputStream(
                new FileOutputStream(file),
                StandardCharsets.UTF_8)){
            if (StrUtils.isNotBlank(platformScript)) {
                sb.append("include_once ").append(ScriptBlockUtils.PLATFORM_PATH + "/" + ScriptBlockUtils.PLATFORM_FILE_NAME).append("\n");
                ZipUtils.writeFile(zos,ScriptBlockUtils.PLATFORM_PATH + "/" + ScriptBlockUtils.PLATFORM_FILE_NAME,platformScript);
            }
            if (StrUtils.isNotBlank(routePlanScript)) {
                sb.append("include_once ").append(ScriptBlockUtils.ROUTE_PATH + "/" + ScriptBlockUtils.ROUTE_FILE_NAME).append("\n");
                ZipUtils.writeFile(zos,ScriptBlockUtils.ROUTE_PATH + "/" + ScriptBlockUtils.ROUTE_FILE_NAME,routePlanScript);
            }
            if (StrUtils.isNotBlank(areaPlanScript)) {
                sb.append("include_once ").append(ScriptBlockUtils.ZONE_PATH + "/" + ScriptBlockUtils.ZONE_FILE_NAME).append("\n");
                ZipUtils.writeFile(zos,ScriptBlockUtils.ZONE_PATH + "/" + ScriptBlockUtils.ZONE_FILE_NAME,areaPlanScript);
            }
            sb.append(startUpFile).append("\n");
            if (StrUtils.isNotBlank(environmentalScript)) {
                sb.append(environmentalScript);
            }
            ZipUtils.writeFile(zos,"startup.txt",sb.toString());
        }catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Long fileId = MinioUtil.zipAndUploadScenarioIgnoreLib(file, null, true);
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

    private String generateEnvironmentalScript(Long scenarioId) {
        Environmental environmental = environmentalService.getEnvironmentalByScenarioId(scenarioId);
        if (ObjectUtil.isNull(environmental)) {
            return null;
        }
        return ScriptBlockUtils.buildEnvironmentalScript(environmental);
    }

    private String generateAreaPlanScript(Long scenarioId) {
        List<AreaPlan> areaPlanList = areaPlanService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(areaPlanList)) {
            return null;
        }
        Map<Long,List<AreaBoundaryPoint>> pointMap = areaBoundaryPointService.selectMapByScenarioId(scenarioId);
        return ScriptBlockUtils.buildAreaPlanScript(areaPlanList,pointMap);
    }

    private String generateGlobalRoutePlanScript(Long scenarioId) {
        List<RoutePlan> routePlanList = routePlanService.selectListByScenarioId(scenarioId);
        Map<Long, List<RouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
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
        Map<Long, RoutePlan> routePlanMap = routePlanService.selectMapPlatformRoutePlanByScenarioId(scenarioId);
        // 路径规划航点 Map
        Map<Long, List<RouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        // 获取指挥链
        List<ChainCommand> chainCommandList = chainCommandService.selectListByScenarioId(scenarioId);
        Map<Long, ChainCommand> chainMap = CollUtils.listToMap(chainCommandList, ChainCommand::getId);
        List<ChainCommandPlatform> chainCommandPlatformList = chainCommandPlatformService.selectListByScenarioId(scenarioId);
        Map<Long, ChainCommandPlatform> chainPlatformMap = CollUtils.listToMap(chainCommandPlatformList, ChainCommandPlatform::getPlatformId);
        return ScriptBlockUtils.buildScenarioPlatformScript(scenarioPlatformList, platformComponentMap,routePlanMap,routeWayPointMap, chainMap,chainPlatformMap);
    }
}
