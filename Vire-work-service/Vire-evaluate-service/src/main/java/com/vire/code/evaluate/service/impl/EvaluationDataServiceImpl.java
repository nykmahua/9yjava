package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.entity.model.EvaluationData;
import com.vire.code.evaluate.mapper.EvalutionDataMapper;
import com.vire.code.evaluate.service.IEvaluationDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 评估数据 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class EvaluationDataServiceImpl extends ServiceImpl<EvalutionDataMapper, EvaluationData> implements IEvaluationDataService {

    @Override
    public List<EvaluationData> listByInfoIds(List<Integer> infoIds) {
        if (infoIds.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<EvaluationData> queryWrapper = new LambdaQueryWrapper<EvaluationData>()
                .in(EvaluationData::getEvaluationDataId, infoIds);
        return list(queryWrapper);
    }
}
