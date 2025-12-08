package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.TemplateParamCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateParamModifyRequest;
import com.vire.code.scenario.module.entity.model.TemplateParam;
import com.vire.code.scenario.module.entity.vo.TemplateParamVo;

import java.util.List;
import java.util.Map;

public interface ITemplateParamService extends IService<TemplateParam> {

    List<TemplateParamVo> getList(Long typeId, String typeName);

    Map<String, TemplateParamVo> getMap(String typeName);

    TemplateParamVo get(long id);

    long create(TemplateParamCreateRequest request);

    void modify(long id, TemplateParamModifyRequest request);

    void remove(long id);

}
