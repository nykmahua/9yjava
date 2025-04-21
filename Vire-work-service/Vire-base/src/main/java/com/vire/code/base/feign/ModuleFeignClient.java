package com.vire.code.base.feign;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.entity.req.ModelMetaInfoQueryForm;
import com.vire.code.base.feign.entity.dto.ParamModuleDTO;
import com.vire.code.base.feign.entity.dto.PlatformDTO;
import com.vire.code.base.feign.entity.vo.ModelMetaInfoVo;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/8 19:02
 */
@FeignClient(value = "module-service", configuration = FeignInterceptor.class)
public interface ModuleFeignClient {

    @GetMapping("/library/info")
    Result<JsonNode> info(@RequestParam Long libraryId);

    @GetMapping("/library/loadToLocal")
    Result<String> loadToLocal(@RequestParam Long libraryId);

    /**
     * 根据模型ID获取所有的子类模型及参数
     */
    @GetMapping("/para-module/copyPlatform/{moduleId}")
    Result<PlatformDTO> getPlatformById(@PathVariable Long moduleId);

    /**
     * 根据组件模板ID查参数
     */
    @GetMapping("/para-module/getInfo/{moduleId}")
    Result<ParamModuleDTO> getParametersByModuleId(@PathVariable Long moduleId);

    /**
     * 获取模型元数据
     */
    @PostMapping("/modelMeta/list")
    Result<Map<String, ModelMetaInfoVo>> listByModuleNameList(@RequestBody List<ModelMetaInfoQueryForm> searchForms);
}
