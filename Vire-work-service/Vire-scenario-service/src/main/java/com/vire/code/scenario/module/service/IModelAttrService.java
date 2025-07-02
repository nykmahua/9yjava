package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.model.ModelAttr;
import com.vire.code.scenario.module.entity.vo.ModelAttrVo;

import java.util.List;

public interface IModelAttrService extends IService<ModelAttr> {

    List<ModelAttrVo> listAll();

}
