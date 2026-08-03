package com.vire.code.base.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.feign.entity.form.MultiOriginDataSetImportRequest;
import com.vire.code.base.feign.entity.para.SaveSimulationDataCsvZipRequest;
import com.vire.code.base.feign.fallback.EvaluateFeignClientFallback;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = "evaluate-service",
        fallback = EvaluateFeignClientFallback.class,
        configuration = FeignInterceptor.class)
public interface EvaluateFeignClient {

    @PostMapping(value = "/dataSet/saveSimulationDataCsvZip2", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<String> saveSimulationDataCsvZip2(SaveSimulationDataCsvZipRequest request);

    @PostMapping(value = "/origin-data-set/import-multi-data-set", consumes = MediaType.APPLICATION_JSON_VALUE)
    void importMultiDataSets(MultiOriginDataSetImportRequest request);

    @PostMapping(value = "/indicator-system-task/delete-by-record-ids")
    Result<Void> deleteIndicatorSystemTaskByRecordIds(@RequestBody List<Long> recordIds);

}
