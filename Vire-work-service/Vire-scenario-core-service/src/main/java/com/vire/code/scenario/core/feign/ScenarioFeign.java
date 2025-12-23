package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "scenario-service",
        path = "/scenario",
        configuration = FeignInterceptor.class)
public interface ScenarioFeign {

    @PostMapping("/update-scenario")
    Result<Void> updateScenario(@RequestParam(value = "scenarioId") Long scenarioId,@RequestParam(value = "fileId") Long fileId);
}
