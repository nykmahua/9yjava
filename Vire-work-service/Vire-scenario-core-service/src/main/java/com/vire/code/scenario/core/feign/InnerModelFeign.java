package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.entity.vo.ModelLibraryVO;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "scenario-service",
        path = "/inner-model",
        contextId = "scenario-service-2",
        configuration = FeignInterceptor.class)
public interface InnerModelFeign {

    @GetMapping
    Result<ModelVO> getModelAll();

    @GetMapping("/get-model-library-path")
    Result<String> selectModelLibraryPath(@RequestParam(value = "modelName") String modelName);

    @GetMapping("/get-model-script-path")
    Result<String> getModelScriptPath(@RequestParam String libraryName, @RequestParam String name);

    /**
     * 查询所有模型，从模型库
     *
     * @param modelName 模型名称
     * @return 模型
     */
    @GetMapping("/select-all-model")
    Result<List<ModelLibraryVO>> selectAllModel(@RequestParam(value = "modelName") String modelName);

}
