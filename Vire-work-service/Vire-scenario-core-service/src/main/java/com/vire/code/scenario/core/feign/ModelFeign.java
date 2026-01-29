package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.feign.vo.OriginModelVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "scenario-service",
        path = "/model",
        contextId = "model-service",
        configuration = FeignInterceptor.class)
public interface ModelFeign {

    @GetMapping("/get-by-name-type")
    Result<OriginModelVo> getModelByNameAndType(@RequestParam(value = "name") String name, @RequestParam(value = "type") String type);


}
