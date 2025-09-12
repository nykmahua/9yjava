package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.ModelCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelModifyRequest;
import com.vire.code.scenario.module.entity.model.Model;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.ModelVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


public interface IModelService extends IService<Model> {

    List<ModelVo> getList(Long modelTypeId, String keyword);

    ModelVo get(@PathVariable Long id);

    long create(@RequestBody ModelCreateRequest request);

    void modify(Long id, ModelModifyRequest request);

    void remove(Long id);

}
