package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.ModelCreateFromTplRequest;
import com.vire.code.scenario.module.entity.form.ModelCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelModifyRequest;
import com.vire.code.scenario.module.entity.model.Model;
import com.vire.code.scenario.module.entity.vo.ModelInfoVO;
import com.vire.code.scenario.module.entity.vo.ModelVo;
import com.vire.code.scenario.scenario.entity.vo.ModelTreeVo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;


public interface IModelService extends IService<Model> {

    List<ModelVo> getList(Long modelTypeId, String type, Boolean templateType, String keyword);

    List<ModelTreeVo> getTree(String keyword);

    ModelVo get(@PathVariable Long id);

    long create(@RequestBody ModelCreateRequest request);

    @Transactional(rollbackFor = Exception.class)
    long createFromTemplate(ModelCreateFromTplRequest request);

    void modify(Long id, ModelModifyRequest request);

    void remove(Long id);

    /**
     * 根据组件 ID 查询模型 Map
     * @param componentIdList 组件 ID 集合
     * @return
     */
    Map<Long, ModelInfoVO> selectMapByPlatComponentId(List<Long> componentIdList);

    /**
     * 查询非模板数据
     * @return
     */
    List<Model> selectListNotTemplate();

    ModelVo getModelByNameAndType(String name, String modelTypeName);
}
