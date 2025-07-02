package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.AddGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.form.DeleteGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.form.EditGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.model.GlobalLayerConfig;
import com.vire.code.scenario.scenario.entity.vo.GlobalLayerConfigVo;

import java.util.List;

public interface IGlobalLayerConfigService extends IService<GlobalLayerConfig> {

    List<GlobalLayerConfigVo> getConfigs();

    void createConfig(AddGlobalLayerConfigPara para);

    void editConfig(EditGlobalLayerConfigPara para);

    void deleteConfig(DeleteGlobalLayerConfigPara para);

}
