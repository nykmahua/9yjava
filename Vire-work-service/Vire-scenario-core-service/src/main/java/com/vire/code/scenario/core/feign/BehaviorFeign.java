package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.feign.vo.Behavior;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "scenario-behavior-service",
        path = "/behavior/category",
        configuration = FeignInterceptor.class)
public interface BehaviorFeign {

    @GetMapping("/select-behavior-map")
    Result<Map<Long,Behavior>> selectMapByIdList(@RequestParam(value = "behaviorIdList") List<Long> behaviorIdList);

    @GetMapping("/get-info")
    Result<Behavior> getInfo(@RequestParam(value = "id")Long id);

    @GetMapping("/get-by-name")
    Result<Behavior> getByName(@RequestParam(value = "name")String name);
}
