package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentValueAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentValue;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 想定平台组件属性值表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-22 15:19:46
 */
public interface IScenarioPlatformComponentValueService extends IService<ScenarioPlatformComponentValue> {


    /**
     * 添加平台组件属性值
     * @param platformComponentValueAddForm 添加数据
     */
    void savePlatformComponentValue(ScenarioPlatformComponentValueAddForm platformComponentValueAddForm);

    /**
     * 获取平台组件值数据
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 组件值数据 key：组件 ID ； value ： 组件属性
     */
    Map<Long, List<ScenarioPlatformComponentValue>> selectMapByScenarioIdAndVersionIdAndPlatformId(Long scenarioId, Long platformId);

    /**
     * 删除属性数据
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @param componentId 组件 ID
     */
    void remove(Long scenarioId, Long platformId, Long componentId);
}