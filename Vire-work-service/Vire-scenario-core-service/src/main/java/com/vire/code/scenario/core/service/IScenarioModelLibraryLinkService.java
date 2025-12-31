package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioModelLibraryLinkAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioModelLibraryLink;

/**
 * <p>
 * 想定关联模型库表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 10:48:46
 */
public interface IScenarioModelLibraryLinkService extends IService<ScenarioModelLibraryLink> {


    /**
     * 保存想定与模型库关联
     * @param scenarioModelLibraryLinkAddForm 保存数据
     */
    void save(ScenarioModelLibraryLinkAddForm scenarioModelLibraryLinkAddForm);
}