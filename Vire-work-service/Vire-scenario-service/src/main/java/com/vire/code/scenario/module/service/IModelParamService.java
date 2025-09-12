package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.ModelParamCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelParamModifyRequest;
import com.vire.code.scenario.module.entity.model.ModelParam;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.ModelParamVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface IModelParamService extends IService<ModelParam> {

    List<ModelParamVo> getList(Long modelId, String keyword);

    ModelParamVo get(@PathVariable Long id);

    long create(@RequestBody ModelParamCreateRequest request);

    void modify(Long id, ModelParamModifyRequest request);

    void remove(Long id);

}
