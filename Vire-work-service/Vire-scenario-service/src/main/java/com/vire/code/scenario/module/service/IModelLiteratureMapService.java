package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.ModelLiteratureAddForm;
import com.vire.code.scenario.module.entity.form.ModelLiteratureLinkAddForm;
import com.vire.code.scenario.module.entity.form.ModelLiteratureRemoveLinkForm;
import com.vire.code.scenario.module.entity.model.ModelLiteratureMap;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.vo.ModelLiteratureMapVo;
import com.vire.code.scenario.module.entity.vo.literature.LiteratureRelevanceVO;

import java.util.List;
import java.util.Map;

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

    /**
     * 获取关联模型信息
     * @param literatureId 文献 ID
     * @return 关联模型信息
     */
    List<LiteratureRelevanceVO> getRelevanceModel(Long literatureId);

    /**
     * 根据资源ID 查询关联模型信息
     * @param resourceIdList 资源 ID
     * @return 关联模型信息
     */
    Map<Long, List<LiteratureRelevanceVO>> selectMapByResourceId(List<Long> resourceIdList);
}
