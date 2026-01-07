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

@FeignClient(value = "scenario-service",
        path = "/platform-type",
        configuration = FeignInterceptor.class)
public interface PlatformTypeFeign {

    @GetMapping("/get-platform-type")
    Result<List<PlatformTypeVO>> getPlatformTypeList(@RequestParam(value = "name") String name);

    @GetMapping("/get-platform-type-info")
    Result<PlatformTypeInfoVO> getPlatformTypeInfo(@RequestParam(value = "id")Long id);

    /**
     * 获取所有模型数据 （平台类型以及组件）
     * @return 模型所有数据
     */
    @GetMapping("get-model-all")
    Result<ModelVO> getModelAll();
}
