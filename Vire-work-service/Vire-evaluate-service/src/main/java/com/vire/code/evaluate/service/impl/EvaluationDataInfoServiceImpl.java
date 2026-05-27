package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.evaluate.entity.model.EvaluationDataInfo;
import com.vire.code.evaluate.mapper.EvalutionDataInfoMapper;
import com.vire.code.evaluate.service.IEvaluationDataInfoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class EvaluationDataInfoServiceImpl extends ServiceImpl<EvalutionDataInfoMapper, EvaluationDataInfo> implements IEvaluationDataInfoService {

    @Override
    public List<EvaluationDataInfo> listByIdsFromSet(Integer dataSetId, Collection<Integer> itemIds) {
        if (itemIds.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<EvaluationDataInfo> queryWrapper = new LambdaQueryWrapper<EvaluationDataInfo>()
                .eq(EvaluationDataInfo::getDataSetId, dataSetId)
                .in(EvaluationDataInfo::getDataItemId, itemIds);
        return list(queryWrapper);
    }

    @Override
    public Map<Integer, EvaluationDataInfo> selectMapByDataSetId(Integer dataSetId) {
        LambdaQueryWrapper<EvaluationDataInfo> queryWrapper = Wrappers.lambdaQuery(EvaluationDataInfo.class)
                .eq(EvaluationDataInfo::getDataSetId, dataSetId);
        List<EvaluationDataInfo> list = list(queryWrapper);
        return CollUtils.listToMap(list,EvaluationDataInfo::getDataItemId);
    }
}
