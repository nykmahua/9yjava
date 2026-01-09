package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.feign.vo.Behavior;
import com.vire.code.scenario.core.feign.vo.ModelVO;
import com.vire.code.scenario.core.feign.vo.PlatformTypeInfoVO;
import com.vire.code.scenario.core.feign.vo.PlatformTypeVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "scenario-service",
        path = "/platform-type",
        contextId = "scenario-service-1",
        configuration = FeignInterceptor.class)
public interface PlatformTypeFeign {

    @GetMapping("/get-platform-type")
    Result<List<PlatformTypeVO>> getPlatformTypeList(@RequestParam(value = "name") String name);

    @GetMapping("/get-platform-type-info")
    Result<PlatformTypeInfoVO> getPlatformTypeInfo(@RequestParam(value = "id")Long id);

    @GetMapping("/get-platform-type-parent")
    Result<List<PlatformTypeVO>> getPlatformTypeParent(@RequestParam(value = "id")Long id,@RequestParam(value = "isSelf",defaultValue = "0")String isSelf);


}
