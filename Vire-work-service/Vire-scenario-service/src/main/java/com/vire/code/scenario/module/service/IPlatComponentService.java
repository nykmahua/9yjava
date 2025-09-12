package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.PlatComponentCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatComponent;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.PlatComponentVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface IPlatComponentService extends IService<PlatComponent> {

    List<PlatComponentVo> getList(Long platTypeId, String keyword);

    PlatComponentVo get(@PathVariable Long id);

    long create(@RequestBody PlatComponentCreateRequest request);

    void modify(Long id, PlatComponentModifyRequest request);

    void remove(Long id);
    
}
