package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.common.ResultPage;
import com.vire.code.evaluate.entity.excel.EvaluateDataImport;
import com.vire.code.evaluate.entity.form.IndicatorDataRelationAddForm;
import com.vire.code.evaluate.entity.model.EvaluationDataInfo;
import com.vire.code.evaluate.entity.model.IndicatorDataRelation;
import com.vire.code.evaluate.entity.vo.ModuleVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指标-评估数据关联 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IIndicatorDataRelationService extends IService<IndicatorDataRelation> {

    void saveRelation(IndicatorDataRelationAddForm addForm);

    List<ModuleVo> queryNodeModules(Integer configId, Integer nodeId);

    /**
     * 通过节点id和配置id获取数据信息
     *
     * @param nodeId   节点id
     * @param configId 配置id
     * @return 关联的数据信息
     */
    List<EvaluationDataInfo> getDataInfoByNodeIdAndConfigId(Integer nodeId, Integer configId);

    /**
     * 通过excel导入评估数据
     *
     * @param configId 配置id
     * @param nodeId   节点id
     * @param file     文件
     */
    List<EvaluateDataImport> importEvaluateDataByExcel(Integer configId, Integer nodeId, MultipartFile file) throws Exception;

    List<EvaluateDataImport> importEvaluateDataByExcel(Integer configId, Map<String, Integer> itemMap, InputStream is, Integer importFlag) throws Exception;

    /**
     * 查询节点关联的外部数据
     *
     * @param configId 配置id
     * @param nodeId   节点id
     * @param pageNum  分页页码，0开始
     * @param pageSize 分页大小
     * @return 外部数据
     */
    ResultPage<EvaluateDataImport> queryNodeExternalData(Integer configId, Integer nodeId, Integer pageNum, Integer pageSize);

    void covertEvtToExcel(InputStream is, OutputStream os) throws IOException;
}
