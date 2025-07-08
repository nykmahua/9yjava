package com.vire.code.evaluate.service;

import cn.hutool.http.server.HttpServerResponse;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.vo.EvaluationDataListVo;
import com.vire.code.evaluate.entity.vo.IndicatorEvaluationRecordVo;
import com.vire.code.evaluate.entity.vo.TreeNode;
import com.vire.code.evaluate.entity.model.IndicatorEvaluationRecord;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指标计算结果 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IIndicatorEvaluationRecordService extends IService<IndicatorEvaluationRecord> {

    List<TreeNode<IndicatorEvaluationRecordVo>> treeByRecordId(Integer recordId, String level, Integer resultLevel, String key);

    void exportXml(Integer recordId, HttpServletResponse response);

    /**
     * 通过评估记录结果id获取各级指标评估结果
     *
     * @param recordId    评估结果id
     * @param level       指标等级
     * @param resultLevel 评估结果
     * @param key         搜索关键词
     * @return 各级指标评估结果
     */
    List<IndicatorEvaluationRecordVo> listByRecordId(Integer recordId, String level, Integer resultLevel, String key);

    /**
     * 获取三级指标节点的来源数据
     *
     * @param configId   配置id
     * @param nodeId     节点id
     * @param dataItemId 数据项id
     */
    EvaluationDataListVo getItemData(Integer configId, Integer nodeId, Integer dataItemId);

    Map<String, Object> dataStatistic(Integer recordId, Integer oneLevel, Integer parentNodeId,
                                      Integer evaluateAim, Integer resultLevel, Integer capabilitySensitive);

    /**
     * 评估结果对比分析
     *
     * @param recordIds    评估记录id
     * @param parentNodeId 指标父节点id
     * @return 对比结果
     */
    List<Map<String, Object>> contrastiveAnalysis(List<Integer> recordIds, Integer parentNodeId);
}
