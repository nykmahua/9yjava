package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.model.EvaluationData;

import java.util.List;

/**
 * <p>
 * 评估数据 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IEvaluationDataService extends IService<EvaluationData> {

    List<EvaluationData> listByInfoIds(List<Integer> infoIds);

}
