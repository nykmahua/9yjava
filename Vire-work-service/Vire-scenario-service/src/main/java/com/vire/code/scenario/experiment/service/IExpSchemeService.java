package com.vire.code.scenario.experiment.service;

import com.vire.code.scenario.experiment.entity.form.ExpSchemeCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpSchemeModifyRequest;
import com.vire.code.scenario.experiment.entity.model.ExpScheme;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.experiment.entity.vo.ExpSchemeVo;

import java.util.List;

public interface IExpSchemeService extends IService<ExpScheme> {

    List<ExpSchemeVo> getSchemes(String keyword);

    long create(ExpSchemeCreateRequest request);

    void modify(long id, ExpSchemeModifyRequest request);

    void remove(long id);

}
