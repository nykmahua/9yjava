package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateFromTplRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatType;
import com.vire.code.scenario.module.entity.vo.PlatTypeTreeVo;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


public interface IPlatTypeService extends IService<PlatType> {

    List<PlatTypeVo> getList(String categoryLevel1, String categoryLevel2, String keyword);

    List<String> getAllSides();

    List<PlatTypeTreeVo> getTree(String side, String keyword);

    PlatTypeVo get(Long id, boolean withTemplate);

    Long getIdByName(String name);

    long create(@RequestBody PlatTypeCreateRequest request);

    @Transactional(rollbackFor = Exception.class)
    long createFromTemplate(PlatTypeCreateFromTplRequest request);

    void modify(Long id, PlatTypeModifyRequest request);

    void remove(Long id);

}
