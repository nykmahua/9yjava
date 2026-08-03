package com.vire.code.base.feign.fallback;

import com.vire.code.base.feign.EvaluateFeignClient;
import com.vire.code.base.feign.entity.form.MultiOriginDataSetImportRequest;
import com.vire.code.base.feign.entity.para.SaveSimulationDataCsvZipRequest;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;

import java.util.List;


public class EvaluateFeignClientFallback implements EvaluateFeignClient {

    public Result<String> saveSimulationDataCsvZip2(SaveSimulationDataCsvZipRequest request) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public void importMultiDataSets(MultiOriginDataSetImportRequest request) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Result<Void> deleteIndicatorSystemTaskByRecordIds(List<Long> recordIds) {
        throw new ServiceException("远程调用失败");
    }

}
