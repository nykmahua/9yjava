package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.ModelLiteratureAddForm;
import com.vire.code.scenario.module.entity.form.ModelLiteratureLinkAddForm;
import com.vire.code.scenario.module.entity.form.ModelLiteratureRemoveLinkForm;
import com.vire.code.scenario.module.entity.model.ModelLiteratureMap;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.vo.ModelLiteratureMapVo;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/6 10:32
 */
public interface IModelLiteratureMapService extends IService<ModelLiteratureMap> {

    /**
     * @param addForm
     * @return 重复信息
     */
    String addLiteraturesAndLinkModel(ParaModule model, ModelLiteratureAddForm addForm);

    List<ModelLiteratureMapVo> literaturesByModelId(Long modelId);

    void addModelLiteratureMap(ParaModule model, ModelLiteratureLinkAddForm addForm);

    void removeModelLiteratureMap(ParaModule model, ModelLiteratureRemoveLinkForm removeForm);

    void literatureRemoveCheck(Long literatureId, String literatureName);
}
