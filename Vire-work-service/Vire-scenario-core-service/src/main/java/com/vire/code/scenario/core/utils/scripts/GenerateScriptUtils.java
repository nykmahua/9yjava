package com.vire.code.scenario.core.utils.scripts;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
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

    @Resource
    private ScenarioFeign scenarioFeign;

    @Value("${init_script_dir:}")
    private String initScriptDir;

    public GenerateScriptUtils(IScenarioPlatformService platformService, IScenarioPlatformComponentService platformComponentService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioRouteWayPointService routeWayPointService, IScenarioAreaPlanService areaPlanService, IScenarioAreaBoundaryPointService areaBoundaryPointService, IScenarioCommandChainService chainCommandService, IScenarioCommandChainPlatformService chainCommandPlatformService) {
        this.platformService = platformService;
        this.platformComponentService = platformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.routeWayPointService = routeWayPointService;
        this.areaPlanService = areaPlanService;
        this.areaBoundaryPointService = areaBoundaryPointService;
        this.chainCommandService = chainCommandService;
        this.chainCommandPlatformService = chainCommandPlatformService;
    }


    public void generateScenarioScript(Long scenarioId) throws IOException {
        Path path = Paths.get(FileUtil.getTmpDirPath(), "project");
        PathUtil.mkdir(path);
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

        if (StrUtils.isNotBlank(platformScript)) {
            sb.append("include_once ").append(ScriptBlockUtils.PLATFORM_PATH + "/" + ScriptBlockUtils.PLATFORM_FILE_NAME).append("\n");
            Path platformPath = path.resolve(ScriptBlockUtils.PLATFORM_PATH);
            PathUtil.mkdir(platformPath);
            Path platformFile = platformPath.resolve(ScriptBlockUtils.PLATFORM_FILE_NAME);
            Files.write(platformFile,platformScript.getBytes(StandardCharsets.UTF_8));
        }

        if (StrUtils.isNotBlank(routePlanScript)) {
            sb.append("include_once ").append(ScriptBlockUtils.ROUTE_PATH + "/" + ScriptBlockUtils.ROUTE_FILE_NAME).append("\n");
            Path routePath = path.resolve(ScriptBlockUtils.ROUTE_PATH);
            PathUtil.mkdir(routePath);
            Path routeFile = routePath.resolve(ScriptBlockUtils.ROUTE_FILE_NAME);
            Files.write(routeFile,routePlanScript.getBytes(StandardCharsets.UTF_8));
        }

        if (StrUtils.isNotBlank(areaPlanScript)) {
            sb.append("include_once ").append(ScriptBlockUtils.ZONE_PATH + "/" + ScriptBlockUtils.ZONE_FILE_NAME).append("\n");
            Path zonePath = path.resolve(ScriptBlockUtils.ZONE_PATH);
            PathUtil.mkdir(zonePath);
            Path zoneFile = zonePath.resolve(ScriptBlockUtils.ZONE_FILE_NAME);
            Files.write(zoneFile,areaPlanScript.getBytes(StandardCharsets.UTF_8));
        }

        sb.append(startUpFile).append("\n");

        if (StrUtils.isNotBlank(environmentalScript)) {
            sb.append(environmentalScript);
        }

        Path startupFile = path.resolve("startup.txt");
        Files.write(startupFile,sb.toString().getBytes(StandardCharsets.UTF_8));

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

    private String generateEnvironmentalScript(Long scenarioId) {
        ScenarioEnvironmental environmental = environmentalService.getEnvironmentalByScenarioId(scenarioId);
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
