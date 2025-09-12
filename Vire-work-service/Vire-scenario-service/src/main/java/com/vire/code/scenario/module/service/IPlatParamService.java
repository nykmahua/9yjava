package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.PlatParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatParamModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatParam;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.PlatParamVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface IPlatParamService extends IService<PlatParam> {

    List<PlatParamVo> getList(Long platTypeId, String keyword);

    PlatParamVo get(@PathVariable Long id);

    long create(@RequestBody PlatParamCreateRequest request);

    void modify(Long id, PlatParamModifyRequest request);

    void remove(Long id);

}
