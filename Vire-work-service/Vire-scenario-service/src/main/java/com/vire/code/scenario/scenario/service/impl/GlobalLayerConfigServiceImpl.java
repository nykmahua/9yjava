package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.convert.IGlobalLayerConfigConvert;
import com.vire.code.scenario.scenario.entity.form.AddGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.form.DeleteGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.form.EditGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.model.GlobalLayerConfig;
import com.vire.code.scenario.scenario.entity.vo.GlobalLayerConfigVo;
import com.vire.code.scenario.scenario.mapper.GlobalLayerConfigMapper;
import com.vire.code.scenario.scenario.service.IGlobalLayerConfigService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GlobalLayerConfigServiceImpl extends ServiceImpl<GlobalLayerConfigMapper, GlobalLayerConfig>
        implements IGlobalLayerConfigService {

    @Resource
    private IGlobalLayerConfigConvert configConvert;


    @Override
    public List<GlobalLayerConfigVo> getConfigs() {
        return this.list().stream().map(c -> configConvert.toVo(c)).collect(Collectors.toList());
    }

    @Override
    public void createConfig(AddGlobalLayerConfigPara para) {
        GlobalLayerConfig config = configConvert.toEntity(para);
        this.save(config);
    }

    @Override
    public void editConfig(EditGlobalLayerConfigPara para) {
        GlobalLayerConfig config = configConvert.toEntity(para);
        this.updateById(config);
    }

    @Override
    public void deleteConfig(DeleteGlobalLayerConfigPara para) {
        List<Long> ids = para.getIds();
        this.removeByIds(ids);
    }

}
