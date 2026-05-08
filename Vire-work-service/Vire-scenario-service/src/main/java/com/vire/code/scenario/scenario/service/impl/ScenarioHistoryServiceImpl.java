package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistorySearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistorySaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistoryEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistoryDeleteRequest;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.ScenarioHistory;
import com.vire.code.scenario.scenario.entity.vo.ScenarioHistoryVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioHistoryInfoVO;
import com.vire.code.scenario.scenario.mapper.ScenarioHistoryMapper;
import com.vire.code.scenario.scenario.service.IScenarioHistoryService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.PageConvertUtil;

import java.util.List;

/**
 * <p>
 * 想定历史表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 11:30:48
 */
@Service
public class ScenarioHistoryServiceImpl extends ServiceImpl<ScenarioHistoryMapper, ScenarioHistory> implements IScenarioHistoryService {


    @Override
    public ScenarioHistory selectByScenarioIdAndVersionId(Long scenarioId, Long versionId) {
        LambdaQueryWrapper<ScenarioHistory> queryWrapper = Wrappers.lambdaQuery(ScenarioHistory.class)
                .eq(ScenarioHistory::getScenarioId, scenarioId)
                .eq(ScenarioHistory::getVersionId, versionId);
        return getOne(queryWrapper);
    }

    @Override
    public void saveOrUpdateScenarioHistory(Scenario scenario) {
        ScenarioHistory scenarioHistory = selectByScenarioIdAndVersionId(scenario.getId(), scenario.getVersionId());
        if (ObjectUtil.isNull(scenarioHistory)) {
            saveScenarioHistory(scenario);
        } else {
            Long id = scenarioHistory.getId();
            ScenarioHistory bean = BeanUtil.toBean(scenario, ScenarioHistory.class);
            bean.setScenarioId(scenario.getId());
            bean.setId(id);
            updateById(bean);
        }
    }

    private void saveScenarioHistory(Scenario scenario) {
        Long id = scenario.getId();
        ScenarioHistory scenarioHistory = BeanUtil.toBean(scenario, ScenarioHistory.class);
        scenarioHistory.setScenarioId(id);
        save(scenarioHistory);
    }

}
