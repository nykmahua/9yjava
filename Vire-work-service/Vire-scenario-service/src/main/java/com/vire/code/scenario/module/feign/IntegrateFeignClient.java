package com.vire.code.scenario.module.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.entity.vo.Result;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/13 9:04
 */
@FeignClient(value = "gateway-service",
        path = "integrate-service",
        configuration = FeignInterceptor.class)
public interface IntegrateFeignClient {

    @GetMapping("/model-list/filter")
    Result<List<IntegrateModelCategoryFeign>> integrateCategory();

    @PostMapping(value = "/model-list/model/export")
    Response downloadFile(@RequestBody List<IntegrationModelExportReq> reqs);

}
