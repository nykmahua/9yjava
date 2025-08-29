package com.vire.code.scenario.experiment.service;

import com.vire.code.scenario.experiment.entity.form.ExpParamCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpParamModifyRequest;
import com.vire.code.scenario.experiment.entity.model.ExpParam;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.experiment.entity.vo.ExpParamVo;

import java.util.List;


public interface IExpParamService extends IService<ExpParam> {

    List<ExpParamVo> getParams(long schemeId);

    long create(ExpParamCreateRequest request);

    void modify(long id, ExpParamModifyRequest request);

    void remove(long id);

}
