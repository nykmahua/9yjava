package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.entity.model.IndicatorSystemEvaluationRecord;
import com.vire.code.evaluate.mapper.IndicatorSystemEvalutionRecordMapper;
import com.vire.code.evaluate.service.IIndicatorSystemEvaluationRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IndicatorSystemEvaluationRecordServiceImpl extends ServiceImpl<IndicatorSystemEvalutionRecordMapper, IndicatorSystemEvaluationRecord> implements IIndicatorSystemEvaluationRecordService {

}
