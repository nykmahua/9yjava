package com.vire.code.scenario.module.service;


import com.vire.code.base.entity.vo.ModelLibraryVO;
import com.vire.code.base.entity.vo.ModelVO;

import java.util.List;

public interface IInnerModelService {

    /**
     * 获取所有模型
     * @return 模型数据
     */
    ModelVO getModelAll();

    /**
     * 查询所有模型
     * @param modelName 模型库名称
     * @return 模型
     */
    List<ModelLibraryVO> selectAllModel(String modelName);
}
