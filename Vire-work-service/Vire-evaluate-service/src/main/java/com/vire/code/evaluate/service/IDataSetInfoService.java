package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.common.ResultPage;
import com.vire.code.evaluate.entity.form.DataSetInfoCreateRequest;
import com.vire.code.evaluate.entity.form.DataSetInfoModifyRequest;
import com.vire.code.evaluate.entity.form.DataSetQueryRequest;
import com.vire.code.evaluate.entity.form.EvaluationDataQueryRequest;
import com.vire.code.evaluate.entity.form.ExcelDatasetUploadResponse;
import com.vire.code.evaluate.entity.form.SaveSimulationDataCsvZipPara;
import com.vire.code.evaluate.entity.model.DataSetInfo;
import com.vire.code.evaluate.entity.vo.DataSetInfoVo;
import com.vire.code.evaluate.entity.vo.EvaluationDataInfoVo;
import com.vire.code.evaluate.entity.vo.EvaluationDataVo;
import com.vire.code.evaluate.entity.vo.TroopTreeVo;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 数据集信息 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IDataSetInfoService extends IService<DataSetInfo> {

    List<TroopTreeVo> troopTree(Integer dataSetId);

    ResultPage<DataSetInfoVo> query(DataSetQueryRequest request);

    List<EvaluationDataInfoVo> getEvaluationDataInfo(Integer dataSetId);

    ResultPage<EvaluationDataVo> getEvaluationData(Integer dataSetId, Integer dataInfoId, EvaluationDataQueryRequest request);

    /**
     * 查询所有数据集
     */
    List<DataSetInfoVo> getAll();

    Integer create(DataSetInfoCreateRequest request);

    void modify(Integer id, DataSetInfoModifyRequest request);

    Integer importDataset(InputStream input, String name);

    void remove(Integer id);

    /**
     * 保存数据到数据集
     */
    void saveSimulationData(JsonNode simulationData);

    void saveSimulationData(SaveSimulationDataCsvZipPara para) throws IOException;

    /**
     * 保存仿真数据，通过压缩的csv文件
     */
    void saveSimulationDataCsvZip(SaveSimulationDataCsvZipPara para);

    ExcelDatasetUploadResponse uploadExcelDataset(InputStream is, String filename) throws IOException;

    Set<String> getDataSetItemNames(Integer dataSetId);
}
