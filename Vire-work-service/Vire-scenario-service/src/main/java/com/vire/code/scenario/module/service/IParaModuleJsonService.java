package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/7 10:56
 */
public interface IParaModuleJsonService extends IService<ParaModuleJson> {

    ParaModuleJson getByModuleId(Long moduleId);

    List<ParaModuleJson> listByModuleIds(Collection<Long> modelIds);

    /**
     * 删除数据
     * @param uniqueId 模型库 ID
     */
    void deleteByLibraryUniqueId(String uniqueId);
}
