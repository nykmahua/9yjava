package com.vire.code.scenario.scenario.controller;

import cn.hutool.core.date.StopWatch;
import com.vire.code.scenario.scenario.entity.form.PlatformAddForm;
import com.vire.code.scenario.scenario.service.IPlatformService;
import io.minio.Result;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RestController("scenario-test")
@Api(tags = "想定测试", value = "想定测试")
public class TestController {

    @Resource
    private IPlatformService platformService;

    public static final Integer num = 1000;

    public static final Integer SCENARIO_ID = 25;

    @GetMapping
    public void test_build_platform(String scenarioEditId) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("构建旧想定平台任务开始");
        String platformNamePrefix = "f-35c_";

        PlatformAddForm platformAddForm;
        for (int i = 0; i < num; i++) {
            double latitude = ThreadLocalRandom.current().nextDouble(-90, 90);
            double longitude = ThreadLocalRandom.current().nextDouble(-180, 180);
            platformAddForm = new PlatformAddForm();
            platformAddForm.setName(platformNamePrefix + i);
            platformAddForm.setPlatType("F-35C");
            platformAddForm.setSide("blue");
            platformAddForm.setLongitude(new BigDecimal(longitude));
            platformAddForm.setLatitude(new BigDecimal(latitude));
            platformAddForm.setAltitude(new BigDecimal(1111));
            platformAddForm.setAltitudeReference("msl");
            platformAddForm.setScenarioEditId(scenarioEditId);
            platformService.savePlatform(platformAddForm);
        }
        stopWatch.stop();
        log.info("构建旧想定平台数量:{},任务耗时:{}秒",num,stopWatch.getTotalTimeSeconds());
    }
}
