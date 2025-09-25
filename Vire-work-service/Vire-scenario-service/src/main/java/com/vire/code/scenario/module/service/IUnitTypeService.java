package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.UnitTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.UnitTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.UnitType;
import com.vire.code.scenario.module.entity.vo.UnitTypeVo;

import java.util.List;

public interface IUnitTypeService extends IService<UnitType> {

    List<UnitTypeVo> getList(String keyword);

    long create(UnitTypeCreateRequest request);

    void modify(long id, UnitTypeModifyRequest request);

    void remove(long id);

}
