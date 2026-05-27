package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.model.EvaluationDataInfo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IEvaluationDataInfoService extends IService<EvaluationDataInfo> {

    /**
     * 从指定数据集中获取指定数据项信息
     * @param dataSetId 数据集id
     * @param itemIds 数据项id
     * @return 评估数据项信息
     */
    List<EvaluationDataInfo> listByIdsFromSet(Integer dataSetId, Collection<Integer> itemIds);

    /**
     * 查询数据项
     * @param dataSetId 数据集 ID
     * @return 数据项
     */
    Map<Integer, EvaluationDataInfo> selectMapByDataSetId(Integer dataSetId);
}
