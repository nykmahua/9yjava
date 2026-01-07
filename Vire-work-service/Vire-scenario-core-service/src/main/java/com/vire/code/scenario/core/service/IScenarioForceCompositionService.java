package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.force.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioForceComposition;
import com.vire.code.scenario.core.entity.vo.scenario.force.ScenarioForceCompositionVO;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 想定兵力编成表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-05 09:57:32
 */
public interface IScenarioForceCompositionService extends IService<ScenarioForceComposition> {

    /**
     * 查询列表
     * @param scenarioForceCompositionSearchForm 查询条件
     * @return 列表数据
     */
    List<ScenarioForceCompositionVO> selectList(ScenarioForceCompositionSearchForm scenarioForceCompositionSearchForm);

    /**
     * 新增兵力编成
     * @param scenarioForceCompositionAddForm 新增数据
     */
    void create(ScenarioForceCompositionAddForm scenarioForceCompositionAddForm);

    /**
     * 编辑兵力编成
     * @param scenarioForceCompositionEditForm 编辑数据
     */
    void update(ScenarioForceCompositionEditForm scenarioForceCompositionEditForm);

    /**
     * 删除兵力编成
     * @param scenarioForceCompositionDeleteForm 删除条件
     */
    void delete(ScenarioForceCompositionDeleteForm scenarioForceCompositionDeleteForm);

    /**
     * 复制
     * @param scenarioForceCompositionCopyForm 复制数据
     */
    void copy(ScenarioForceCompositionCopyForm scenarioForceCompositionCopyForm);

    /**
     * 导出 Excel
     * @param scenarioForceCompositionCopyForm 查询数据
     */
    void exportExcel(ScenarioForceCompositionCopyForm scenarioForceCompositionCopyForm, HttpServletResponse response) throws IOException;
}