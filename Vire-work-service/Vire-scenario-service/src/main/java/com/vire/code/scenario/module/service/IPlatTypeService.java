package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatType;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


public interface IPlatTypeService extends IService<PlatType> {

    List<PlatTypeVo> getList(String categoryLevel1, String categoryLevel2, String keyword);

    PlatTypeVo get(@PathVariable Long id);

    long create(@RequestBody PlatTypeCreateRequest request);

    void modify(Long id, PlatTypeModifyRequest request);

    void remove(Long id);

}
