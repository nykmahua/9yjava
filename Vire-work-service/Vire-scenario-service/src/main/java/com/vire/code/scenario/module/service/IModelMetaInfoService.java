package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoAddForm;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoQueryForm;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoSearchForm;
import com.vire.code.scenario.module.entity.model.ModelMetaInfo;
import com.vire.code.scenario.module.entity.vo.ModelMetaInfoVo;

import java.util.List;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 11:02
 */
public interface IModelMetaInfoService extends IService<ModelMetaInfo> {

    void save(ModelMetaInfoAddForm addForm);

    ResultPage<ModelMetaInfoVo> search(ModelMetaInfoSearchForm searchForm);

    Map<String, ModelMetaInfoVo> listByModuleNameList(List<ModelMetaInfoQueryForm> queryForms);

    List<ModelMetaInfoVo> listAll();

    void remove(String module);

    /**
     * 获取指定资源的详情
     * @param moduleNames 平台模型名称
     * @return
     */
    Map<String, ModelMetaInfoVo> infoMap(List<String> moduleNames);
}
