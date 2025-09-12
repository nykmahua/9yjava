package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.dto.ScriptFile;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.IScriptGenerateService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
public class ScriptGenerateService implements IScriptGenerateService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ModelParamMapper modelParamMapper;

    @Autowired
    private PlatTypeMapper platTypeMapper;

    @Autowired
    private PlatParamMapper platParamMapper;

    @Autowired
    private PlatComponentMapper platComponentMapper;

    @Autowired
    private PlatComponentParamMapper platComponentParamMapper;

    @Override
    public String genComponentScript(long id) {
        Model model = getModel(id);
        Map<String, String> params = getModelParams(id);
        String template = model.getTemplate();
        return render(template, params);
    }

    public void genPlatformTypeScript(long id) {

    }

    public void genPlatformTypeComponentScript(long id) {

    }

    public Model getModel(long id) {
        Model model = modelMapper.selectById(id);
        if (model == null) {
            log.warn("组件模型 {} 不存在", id);
            throw new ServiceException("组件模型不存在");
        }
        return model;
    }

    public Map<String, String> getModelParams(long modelId) {
        List<ModelParam> params = modelParamMapper.selectList(Wrappers.
                <ModelParam>lambdaQuery().eq(ModelParam::getModelId, modelId));
        return params.stream().collect(Collectors.toMap(ModelParam::getName,
                p -> p.getValue() + " " + p.getUnit())
        );
    }

    public PlatType getPlatType(long id) {
        PlatType platType = platTypeMapper.selectById(id);
        if (platType == null) {
            log.warn("平台类型 {} 不存在", id);
            throw new ServiceException("平台类型不存在");
        }
        return platType;
    }

    public Map<String, String> getPlatParams(long platId) {
        List<PlatParam> params = platParamMapper.selectList(Wrappers.
                <PlatParam>lambdaQuery().eq(PlatParam::getPlatTypeId, platId));
        return params.stream().collect(Collectors.toMap(PlatParam::getName,
                p -> p.getValue() + " " + p.getUnit())
        );
    }

    public List<PlatComponent> getPlatComponents(long platId) {
        return platComponentMapper.selectList(Wrappers.<PlatComponent>lambdaQuery()
                .eq(PlatComponent::getPlatTypeId, platId));
    }

    public Map<String, String> getPlatComponentParams(long componentId) {
        List<PlatComponentParam> params = platComponentParamMapper.selectList(Wrappers.
                <PlatComponentParam>lambdaQuery().eq(PlatComponentParam::getComponentId, componentId));
        return params.stream().collect(Collectors.toMap(PlatComponentParam::getName,
                p -> p.getValue() + " " + p.getUnit())
        );
    }

    public String render(String template, Map<String, String> params) {
        String script = template;
        for (String key : params.keySet()) {
            script = script.replace("$" + key + "$", params.get(key));
        }
        return script;
    }

    public void scriptFilesToArchive(List<ScriptFile> files, OutputStream os) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(os)) {
            for (ScriptFile file : files) {
                ZipEntry entry = new ZipEntry(file.getDir() + "/" + file.getFileName());
                zos.putNextEntry(entry);
                IOUtils.write(file.getContent(), zos);
                zos.closeEntry();
            }
        }
    }

}
