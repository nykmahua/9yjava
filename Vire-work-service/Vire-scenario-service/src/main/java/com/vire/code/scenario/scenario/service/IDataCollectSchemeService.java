package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DataCollectScheme;
import com.vire.code.scenario.scenario.entity.vo.DataCollectSchemeVo;

import java.util.List;

public interface IDataCollectSchemeService extends IService<DataCollectScheme> {


    List<DataCollectSchemeVo> getList();

    DataCollectSchemeVo getById(Long id);

    String getTemplateByName(String name);

    String replaceVarValue(String template, List<String> enabledIndexes);

    Long create(DataCollectSchemeCreateRequest request);

    void modify(Long id, DataCollectSchemeModifyRequest request);

    void remove(Long id);

}
