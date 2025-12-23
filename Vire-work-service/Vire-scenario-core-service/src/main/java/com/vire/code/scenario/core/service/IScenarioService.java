package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.Scenario;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;

import java.util.List;

/**
 * <p>
 * 仿真想定表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:01:08
 */
public interface IScenarioService extends IService<Scenario> {


    /**
     * 获取想定列表
     * @param scenarioSearchForm 想定查询数据
     * @return
     */
    List<ScenarioVO> selectScenarioVOList(ScenarioSearchForm scenarioSearchForm);

    /**
     * 保存想定
     * @param scenarioAddForm 想定添加数据
     */
    Long saveScenario(ScenarioAddForm scenarioAddForm);

    /**
     * 编辑想定
     * @param scenarioEditForm 想定编辑数据
     */
    void editScenario(ScenarioEditForm scenarioEditForm);

    /**
     * 删除想定
     * @param scenarioId 想定 ID
     */
    void deleteScenario(Long scenarioId);

    /**
     * 更改当前想定使用版本
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void editUseVersion(Long scenarioId,Long versionId);

    /**
     * 获取当前想定使用版本ID
     * @param scenarioId 想定ID
     * @return 版本 ID
     */
    Long getUseVersion(Long scenarioId);

}