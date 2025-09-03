package com.vire.code.scenario.experiment.service;

import com.vire.code.scenario.experiment.entity.form.ExpFactorCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpFactorModifyRequest;
import com.vire.code.scenario.experiment.entity.model.ExpFactor;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.experiment.entity.vo.ExpFactorVo;

import java.util.List;


public interface IExpFactorService extends IService<ExpFactor> {

    List<ExpFactorVo> getFactors(long schemeId);

    long create(ExpFactorCreateRequest request);

    void modify(long id, ExpFactorModifyRequest request);

    void remove(long id);

}
