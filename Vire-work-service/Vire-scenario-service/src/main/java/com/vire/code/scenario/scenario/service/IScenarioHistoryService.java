package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistorySearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistorySaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistoryEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistoryDeleteRequest;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.ScenarioHistory;
import com.vire.code.scenario.scenario.entity.vo.ScenarioHistoryVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioHistoryInfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * <p>
 * 想定历史表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 11:30:48
 */
public interface IScenarioHistoryService extends IService<ScenarioHistory> {

    /**
     * 根据想定 ID 和 版本 ID 查询历史数据
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     * @return 想定历史数据
     */
    ScenarioHistory selectByScenarioIdAndVersionId(Long scenarioId, Long versionId);

    /**
     * 保存或修改想定历史
     * @param scenario 想定历史
     */
    void saveOrUpdateScenarioHistory(Scenario scenario);
}
