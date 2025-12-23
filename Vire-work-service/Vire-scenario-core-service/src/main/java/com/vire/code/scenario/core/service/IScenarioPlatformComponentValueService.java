package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentValueAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentValue;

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
}