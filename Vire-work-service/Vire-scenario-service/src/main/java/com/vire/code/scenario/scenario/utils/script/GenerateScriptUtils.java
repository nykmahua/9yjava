package com.vire.code.scenario.scenario.utils.script;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.*;
import com.vire.code.scenario.scenario.entity.vo.FileTreeVo;
import com.vire.code.scenario.scenario.service.*;
import com.vire.code.scenario.scenario.utils.CollUtils;
import com.vire.code.scenario.scenario.utils.StrUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

    private final IAreaPlanService areaPlanService;

    private final IAreaBoundaryPointService areaBoundaryPointService;

    private final IChainCommandService chainCommandService;

    private final IChainCommandPlatformService chainCommandPlatformService;

    public GenerateScriptUtils(IScenarioPlatformService platformService, IScenarioPlatformComponentService platformComponentService, IEnvironmentalService environmentalService, IRoutePlanService routePlanService, IAreaPlanService areaPlanService, IAreaBoundaryPointService areaBoundaryPointService, IChainCommandService chainCommandService, IChainCommandPlatformService chainCommandPlatformService) {
        this.platformService = platformService;
        this.platformComponentService = platformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.areaPlanService = areaPlanService;
        this.areaBoundaryPointService = areaBoundaryPointService;
        this.chainCommandService = chainCommandService;
        this.chainCommandPlatformService = chainCommandPlatformService;
    }


    public void generateScenarioScript(Long scenarioId,String rootPath,String startUpFile) {
        // 1.生成平台脚本
        String platformScript = generatePlatformScript(scenarioId);
        // 2.生成路径规划脚本
        String routePlanScript = generateRoutePlanScript(scenarioId);
        // 3.生成区域规划脚本
        String areaPlanScript = generateAreaPlanScript(scenarioId);

        Path startUpPath = Paths.get(rootPath, startUpFile);
        if (!FileUtil.exist(startUpPath.toAbsolutePath().toString())) {
            throw new ServiceException("启动文件未找到");
        }
        // 覆盖写入文件
        try {
            if (StrUtils.isNotBlank(platformScript)) {
                Path platformPath = ScriptBlockUtils.getPlatformPath(rootPath);
                Files.write(platformPath,platformScript.getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
                log.info("覆盖写入平台脚本至本地文件成功");
            }

            if (StrUtils.isNotBlank(routePlanScript)) {
                Path routePlanPath = ScriptBlockUtils.getRoutePlanPath(rootPath);
                Files.write(routePlanPath,routePlanScript.getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
                log.info("覆盖写入路径规划脚本至本地文件成功");
            }

            if (StrUtils.isNotBlank(areaPlanScript)) {
                Path areaPlanPath = ScriptBlockUtils.getAreaPlanPath(rootPath);
                Files.write(areaPlanPath,areaPlanScript.getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
                log.info("覆盖写入区域规划脚本至本地文件成功");
            }

            Environmental environmental = environmentalService.getEnvironmentalByScenarioId(scenarioId);
            if (ObjectUtil.isNotNull(environmental)) {
                ScriptBlockUtils.writeEnvironmentalScript(environmental,rootPath + "/" + startUpFile);
                log.info("写入环境脚本至本地文件成功");
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("覆盖写入文件失败");
        }
    }

    private String generateAreaPlanScript(Long scenarioId) {
        List<AreaPlan> areaPlanList = areaPlanService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(areaPlanList)) {
            return null;
        }
        Map<Long,List<AreaBoundaryPoint>> pointMap = areaBoundaryPointService.selectMapByScenarioId(scenarioId);
        return ScriptBlockUtils.buildAreaPlanScript(areaPlanList,pointMap);
    }

    private String generateRoutePlanScript(Long scenarioId) {
        List<RoutePlan> routePlanList = routePlanService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(routePlanList)) {
            return null;
        }
        return ScriptBlockUtils.buildRoutePlanScript(routePlanList);
    }

    private String generatePlatformScript(Long scenarioId) {
        List<ScenarioPlatform> scenarioPlatformList = platformService.selectListByScenarioId(scenarioId);
        if (CollUtils.isEmpty(scenarioPlatformList)) {
            return null;
        }
        Map<Long, List<ScenarioPlatformComponent>> platformComponentMap = platformComponentService.selectMapByScenarioId(scenarioId);
        // 获取指挥链
        List<ChainCommand> chainCommandList = chainCommandService.selectListByScenarioId(scenarioId);
        Map<Long, ChainCommand> chainMap = CollUtils.listToMap(chainCommandList, ChainCommand::getId);
        List<ChainCommandPlatform> chainCommandPlatformList = chainCommandPlatformService.selectListByScenarioId(scenarioId);
        Map<Long, ChainCommandPlatform> chainPlatformMap = CollUtils.listToMap(chainCommandPlatformList, ChainCommandPlatform::getPlatformId);
        return ScriptBlockUtils.buildScenarioPlatformScript(scenarioPlatformList, platformComponentMap, chainMap,chainPlatformMap);
    }
}
