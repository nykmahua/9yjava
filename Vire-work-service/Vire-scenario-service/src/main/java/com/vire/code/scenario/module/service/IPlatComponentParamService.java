package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.PlatComponentParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentParamModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatComponentParam;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.PlatComponentParamVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


public interface IPlatComponentParamService extends IService<PlatComponentParam> {

    List<PlatComponentParamVo> getList(Long platTypeId, String keyword);

    PlatComponentParamVo get(@PathVariable Long id);

    long create(@RequestBody PlatComponentParamCreateRequest request);

    void modify(Long id, PlatComponentParamModifyRequest request);

    void remove(Long id);
    
}
