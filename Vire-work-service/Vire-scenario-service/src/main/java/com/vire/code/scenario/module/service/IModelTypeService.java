package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.ModelTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.ModelType;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.ModelTypeTreeVo;
import com.vire.code.scenario.module.entity.vo.ModelTypeVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

public interface IModelTypeService extends IService<ModelType> {

    List<ModelTypeTreeVo> getTree(String keyword);

    List<ModelTypeVo> getList(String keyword);

    ModelTypeVo get(@PathVariable Long id);

    long create(@RequestBody ModelTypeCreateRequest request);

    void modify(Long id, ModelTypeModifyRequest request);

    void remove(Long id);

    Map<Long, ModelType> selectMap();
}
