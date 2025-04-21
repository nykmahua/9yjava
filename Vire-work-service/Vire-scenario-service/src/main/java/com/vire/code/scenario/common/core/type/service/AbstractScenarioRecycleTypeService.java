package com.vire.code.scenario.common.core.type.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.consts.Constants;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:34
 */
public abstract class AbstractScenarioRecycleTypeService extends AbstractRecycleTypeService {

    private final int TYPE;

    public AbstractScenarioRecycleTypeService(int type) {
        this.TYPE = type;
    }

    @Override
    public int getType() {
        return TYPE;
    }

    /**
     * 搜索名称包含keyword的来源记录
     * @param keyword
     * @return
     */
    @Override
    public Map<Long, String> searchSourceName(String keyword) {
        int isCase;
        if (RecycleEnum.CASE.getCode() == TYPE) {
            isCase = Constants.IS_CASE_YES;
        } else {
            isCase = Constants.IS_CASE_NO;
        }
        LambdaQueryWrapper<Scenario> queryWrapper = new LambdaQueryWrapper<Scenario>()
                .select(Scenario::getId, Scenario::getScenarioName)
                .eq(Scenario::getIsDelete, CommonConstants.TRUE)
                .eq(Scenario::getIsCase, isCase)
                .like(Scenario::getScenarioName, keyword);
        return getScenarioService().list(queryWrapper).stream()
                .collect(Collectors.toMap(Scenario::getId, Scenario::getScenarioName, (a1, a2) -> a2));
    }

    /**
     * 获取指定sourceId对应的名称
     * @param sourceIdList
     * @return
     */
    @Override
    public Map<Long, String> getSourceName(List<Long> sourceIdList) {
        if (CollectionUtil.isEmpty(sourceIdList)) {
            return Collections.emptyMap();
        }
        int isCase;
        if (RecycleEnum.CASE.getCode() == TYPE) {
            isCase = Constants.IS_CASE_YES;
        } else {
            isCase = Constants.IS_CASE_NO;
        }
        LambdaQueryWrapper<Scenario> queryWrapper = new LambdaQueryWrapper<Scenario>()
                .select(Scenario::getId, Scenario::getScenarioName)
                .eq(Scenario::getIsDelete, CommonConstants.TRUE)
                .eq(Scenario::getIsCase, isCase)
                .in(Scenario::getId, sourceIdList);
        return getScenarioService().list(queryWrapper).stream()
                .collect(Collectors.toMap(Scenario::getId, Scenario::getScenarioName, (a1, a2) -> a2));
    }

    @Override
    public void clear(Long sourceId) {
        getScenarioService().clear(sourceId);
    }

    @Override
    public void recover(Long sourceId) {
        getScenarioService().recover(sourceId);
    }

    abstract IScenarioService getScenarioService();

}
