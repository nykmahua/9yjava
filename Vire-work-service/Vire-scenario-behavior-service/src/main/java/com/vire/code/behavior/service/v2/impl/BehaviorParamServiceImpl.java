package com.vire.code.behavior.service.v2.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import com.vire.code.behavior.mapper.v2.BehaviorParamMapper;
import com.vire.code.behavior.service.v2.IBehaviorParamService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为库参数表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-06 17:03:34
 */
@Service
public class BehaviorParamServiceImpl extends ServiceImpl<BehaviorParamMapper, BehaviorParam> implements IBehaviorParamService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBehaviorParam(List<BehaviorParam> variables, Long businessId, String businessType) {
        if (CollUtils.isEmpty(variables)) {
            return;
        }
        for (BehaviorParam variable : variables) {
            variable.setBusinessType(businessType);
            variable.setBusinessId(businessId);
        }
        saveBatch(variables);
    }

    @Override
    public List<BehaviorParam> selectBehaviorParamByBusinessIdAndBusinessType(Long id, String businessType) {
        LambdaQueryWrapper<BehaviorParam> queryWrapper = Wrappers.lambdaQuery(BehaviorParam.class)
                .eq(BehaviorParam::getBusinessId, id)
                .eq(BehaviorParam::getBusinessType, businessType)
                .orderByAsc(BehaviorParam::getSort);
        return list(queryWrapper);
    }

    @Override
    public Map<Long, List<BehaviorParam>> selectBehaviorParamByBusinessIdAndBusinessType(List<Long> businessIdList, String businessType) {
        if (CollUtils.isEmpty(businessIdList)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<BehaviorParam> queryWrapper = Wrappers.lambdaQuery(BehaviorParam.class)
                .in(BehaviorParam::getBusinessId, businessIdList)
                .eq(BehaviorParam::getBusinessType, businessType)
                .orderByAsc(BehaviorParam::getSort);
        List<BehaviorParam> paramList = list(queryWrapper);
        return CollUtils.groupBy(paramList,BehaviorParam::getBusinessId);
    }

    @Override
    public List<BehaviorParam> getInfo(Long id, String businessType) {
        LambdaQueryWrapper<BehaviorParam> queryWrapper = Wrappers.lambdaQuery(BehaviorParam.class)
                .eq(BehaviorParam::getBusinessId, id)
                .eq(BehaviorParam::getBusinessType, businessType);
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBehaviorParam(List<BehaviorParam> variables, Long businessId, String businessType) {
        removeByBusinessIdAndBusinessType(businessId,businessType);
        saveBehaviorParam(variables,businessId,businessType);
    }

    @Override
    public void deleteByBusinessIdAndBusinessType(List<Long> businessIds, String businessType) {
        if (CollUtils.isEmpty(businessIds)) {
            return;
        }
        LambdaQueryWrapper<BehaviorParam> queryWrapper = Wrappers.lambdaQuery(BehaviorParam.class)
                .in(BehaviorParam::getBusinessId, businessIds)
                .eq(BehaviorParam::getBusinessType, businessType);
        remove(queryWrapper);
    }

    private void removeByBusinessIdAndBusinessType(Long businessId,String businessType) {
        LambdaQueryWrapper<BehaviorParam> queryWrapper = Wrappers.lambdaQuery(BehaviorParam.class)
                .eq(BehaviorParam::getBusinessId, businessId)
                .eq(BehaviorParam::getBusinessType, businessType);
        remove(queryWrapper);
    }
}
