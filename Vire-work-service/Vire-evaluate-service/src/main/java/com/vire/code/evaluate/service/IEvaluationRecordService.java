package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.vo.EvaluationRecordVo;
import com.vire.code.evaluate.entity.model.EvaluationRecord;

import java.util.List;

/**
 * <p>
 * 指标体系计算结果 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IEvaluationRecordService extends IService<EvaluationRecord> {

    List<EvaluationRecordVo> listAll(String key);

    EvaluationRecordVo getRecordVOById(Integer recordId);
}
