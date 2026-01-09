package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "scenario-service",
        path = "/inner-model",
        contextId = "scenario-service-2",
        configuration = FeignInterceptor.class)
public interface InnerModelFeign {

    @GetMapping
    Result<ModelVO> getModelAll();
}
