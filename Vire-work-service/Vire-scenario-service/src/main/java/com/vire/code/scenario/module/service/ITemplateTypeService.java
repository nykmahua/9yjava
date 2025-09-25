package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.TemplateTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.TemplateType;
import com.vire.code.scenario.module.entity.vo.TemplateTypeVo;

import java.util.List;


public interface ITemplateTypeService extends IService<TemplateType> {

    List<TemplateTypeVo> getList(String keyword);

    TemplateTypeVo get(long id);

    long create( TemplateTypeCreateRequest request);

    void modify(long id, TemplateTypeModifyRequest request);

    void remove(long id);

}
