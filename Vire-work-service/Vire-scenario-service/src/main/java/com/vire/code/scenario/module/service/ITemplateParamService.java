package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.TemplateParamCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateParamModifyRequest;
import com.vire.code.scenario.module.entity.model.TemplateParam;
import com.vire.code.scenario.module.entity.vo.TemplateParamVo;
import com.vire.code.scenario.module.entity.vo.TemplateTypeVo;

import java.util.List;

public interface ITemplateParamService extends IService<TemplateParam> {

    List<TemplateParamVo> getList(long id);

    TemplateParamVo get(long id);

    long create(TemplateParamCreateRequest request);

    void modify(long id, TemplateParamModifyRequest request);

    void remove(long id);

}
