package com.vire.code.scenario.core.controller;

import cn.hutool.core.date.StopWatch;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformAddForm;
import com.vire.code.scenario.core.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RestController("/scenario-test")
@Api(value = "想定测试")
public class TestController {

    @Resource
    private IScenarioService scenarioService;

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @Resource
    private IScenarioPlatformParamService scenarioPlatformParamService;

    @Resource
    private IScenarioPlatformComponentService scenarioPlatformComponentService;

    @Resource
    private IScenarioPlatformComponentParamService scenarioPlatformComponentParamService;

    @Resource
    private IScenarioAreaPlanService scenarioAreaPlanService;

    @Resource
    private IScenarioAreaBoundaryPointService scenarioAreaBoundaryPointService;

    @Resource
    private IScenarioRoutePlanService scenarioRoutePlanService;

    @Resource
    private IScenarioRouteWayPointService scenarioRouteWayPointService;

    @Resource
    private IScenarioTaskAllocationService scenarioTaskAllocationService;

    @Resource
    private IScenarioForceCompositionService scenarioForceCompositionService;

    @Resource
    private IScenarioCommandChainService scenarioCommandChainService;

    @Resource
    private IScenarioCommandChainPlatformService scenarioCommandChainPlatformService;

    @Resource
    private IScenarioEnvironmentalService scenarioEnvironmentalService;

    public static final Integer num = 1000;

    public static final Long SCENARIO_ID = 7L;

    @PostMapping
    @ApiOperation(value = "构建想定平台")
    public void test_build_platform() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("构建新想定平台任务开始");
        String platformNamePrefix = "F-35C_";

        ScenarioPlatformAddForm scenarioPlatformAddForm;
        for (int i = 0; i < num; i++) {
            double latitude = ThreadLocalRandom.current().nextDouble(-90, 90);
            double longitude = ThreadLocalRandom.current().nextDouble(-180, 180);

            scenarioPlatformAddForm = new ScenarioPlatformAddForm();
            scenarioPlatformAddForm.setScenarioId(SCENARIO_ID);
            scenarioPlatformAddForm.setName(platformNamePrefix + i);
            scenarioPlatformAddForm.setPlatType("F-35C");
            scenarioPlatformAddForm.setPlatformTypeId(6L);
            scenarioPlatformAddForm.setSide("blue");
            scenarioPlatformAddForm.setLatitude(new BigDecimal(latitude));
            scenarioPlatformAddForm.setLongitude(new BigDecimal(longitude));
            scenarioPlatformAddForm.setAltitude(new BigDecimal(1111));
            scenarioPlatformAddForm.setAltitudeReference("msl");
            scenarioPlatformService.saveScenarioPlatform(scenarioPlatformAddForm);
        }
        stopWatch.stop();
        log.info("构建新想定平台数量:{},任务耗时:{}秒",num,stopWatch.getTotalTimeSeconds());
    }
}
