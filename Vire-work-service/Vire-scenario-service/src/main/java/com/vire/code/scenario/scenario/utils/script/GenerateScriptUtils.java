package com.vire.code.scenario.scenario.utils.script;

import com.vire.code.scenario.scenario.entity.vo.FileTreeVo;
import com.vire.code.scenario.scenario.service.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * 想定脚本文件生成工具类
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:06
 */
@Component
public class GenerateScriptUtils {

    private final IScenarioPlatformService platformService;

    private final IEnvironmentalService environmentalService;

    private final IRoutePlanService routePlanService;

    private final IAreaPlanService areaPlanService;

    private final IChainCommandService chainCommandService;

    public GenerateScriptUtils(IScenarioPlatformService platformService, IEnvironmentalService environmentalService, IRoutePlanService routePlanService, IAreaPlanService areaPlanService, IChainCommandService chainCommandService) {
        this.platformService = platformService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.areaPlanService = areaPlanService;
        this.chainCommandService = chainCommandService;
    }


    public static List<FileTreeVo> generateScenarioScript(Long scenarioId) {
        List<FileTreeVo> result = new ArrayList<>();
        // 1.生成平台脚本
        generatePlatformScript(scenarioId);
        // 2.生成指挥链脚本
        generateChainCommandScript(scenarioId);
        // 3.生成路径规划脚本
        generateRoutePlanScript(scenarioId);
        // 4.生成区域规划脚本
        generateAreaPlanScript(scenarioId);
        // 5.生成环境配置脚本
        generateEnvironmentalScript(scenarioId);
        return result;
    }

    private static void generateEnvironmentalScript(Long scenarioId) {

    }

    private static void generateAreaPlanScript(Long scenarioId) {

    }

    private static void generateRoutePlanScript(Long scenarioId) {

    }

    private static void generateChainCommandScript(Long scenarioId) {

    }

    private static void generatePlatformScript(Long scenarioId) {

    }
}
