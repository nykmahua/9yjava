package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.IModelExchangeService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.ZipUtil;
import com.vire.code.scenario.module.utils.exchange.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ModelExchangeServiceImpl implements IModelExchangeService {

    @Autowired
    private ModelTypeMapper modelTypeMapper;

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
    public void exportAll(OutputStream os) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportComponentGroups(dir);
        exportComponents(dir);
        exportPlatformTypes(dir);
        export(dir, os);
    }

    @Override
    public void exportComponentGroups(OutputStream os, Long... filterIds) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportComponentGroups(dir, filterIds);
        export(dir, os);
    }

    private void exportComponentGroups(Path dir, Long... filterIds) throws IOException {
        List<ComponentGroup> componentGroups = getComponentGroups(filterIds);
        saveAsJson(dir, "component-groups.json", componentGroups);
    }

    @Override
    public void exportComponents(OutputStream os, Long... filterIds) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportComponents(dir, filterIds);
        export(dir, os);
    }

    private void exportComponents(Path dir, Long... filterIds) throws IOException {
        List<Component> components = getComponents(filterIds);
        Map<Long, List<ComponentParam>> componentParams = getComponentParams(filterIds);
        components.forEach(component -> component.setParams(componentParams.get(component.getId())));
        saveAsJson(dir, "components.json", components);
    }

    @Override
    public void exportPlatformTypes(OutputStream os, Long... filterIds) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportPlatformTypes(dir, filterIds);
        export(dir, os);
    }

    private void exportPlatformTypes(Path dir, Long... filterIds) throws IOException {
        List<PlatformType> platformTypes = getPlatformTypes(filterIds);
        Map<Long, List<PlatformTypeParam>> platformTypeParams = getPlatformTypeParams(filterIds);
        Map<Long, List<PlatformTypeComponent>> platformTypeComponents = getPlatformTypeComponents(filterIds);

        Set<Long> platformTypeComponentIds = new HashSet<>();
        platformTypeComponents.forEach((k, v) -> {
            for (PlatformTypeComponent c : v) {
                platformTypeComponentIds.add(c.getId());
            }
        });
        Map<Long, List<PlatformTypeComponentParam>> platformTypeComponentParams =
                getPlatformTypeComponentParams(platformTypeComponentIds.toArray(new Long[0]));

        platformTypeComponents.forEach((k, v) -> {
            for (PlatformTypeComponent c : v) {
                c.setParams(platformTypeComponentParams.get(c.getId()));
            }
        });

        for (PlatformType platformType : platformTypes) {
            platformType.setParams(platformTypeParams.get(platformType.getId()));
            platformType.setComponents(platformTypeComponents.get(platformType.getId()));
        }

        saveAsJson(dir, "platform-types.json", platformTypes);
    }

    private List<ComponentGroup> getComponentGroups(Long... filterIds) {
        return loadData(query -> modelTypeMapper.selectList(query),
                ModelType::getId, filterIds)
                .stream().map(a -> {
                    ComponentGroup g = new ComponentGroup();
                    BeanUtils.copyProperties(a, g);
                    return g;
                }).collect(Collectors.toList());
    }

    private List<Component> getComponents(Long... filterIds) {
        return loadData(query -> modelMapper.selectList(query),
                Model::getId, filterIds)
                .stream().map(a -> {
                    Component c = new Component();
                    BeanUtils.copyProperties(a, c);
                    return c;
                }).collect(Collectors.toList());
    }

    private Map<Long, List<ComponentParam>> getComponentParams(Long... filterIds) {
        return loadData(query -> modelParamMapper.selectList(query),
                ModelParam::getModelId, filterIds)
                .stream().map(a -> {
                    ComponentParam p = new ComponentParam();
                    BeanUtils.copyProperties(a, p);
                    return p;
                })
                .collect(Collectors.groupingBy(ComponentParam::getModelId));
    }

    private List<PlatformType> getPlatformTypes(Long... filterIds) {
        return loadData(query -> platTypeMapper.selectList(query),
                PlatType::getId, filterIds)
                .stream().map(a -> {
                    PlatformType p = new PlatformType();
                    BeanUtils.copyProperties(a, p);
                    return p;
                }).collect(Collectors.toList());
    }

    private Map<Long, List<PlatformTypeParam>> getPlatformTypeParams(Long... filterIds) {
        return loadData(query -> platParamMapper.selectList(query),
                PlatParam::getPlatTypeId, filterIds)
                .stream().map(a -> {
                    PlatformTypeParam p = new PlatformTypeParam();
                    BeanUtils.copyProperties(a, p);
                    return p;
                })
                .collect(Collectors.groupingBy(PlatformTypeParam::getPlatTypeId));
    }

    private Map<Long, List<PlatformTypeComponent>> getPlatformTypeComponents(Long... filterIds) {
        return loadData(query -> platComponentMapper.selectList(query),
                PlatComponent::getPlatTypeId, filterIds)
                .stream().map(a -> {
                    PlatformTypeComponent p = new PlatformTypeComponent();
                    BeanUtils.copyProperties(a, p);
                    return p;
                })
                .collect(Collectors.groupingBy(PlatformTypeComponent::getPlatTypeId));
    }

    private Map<Long, List<PlatformTypeComponentParam>> getPlatformTypeComponentParams(Long... filterIds) {
        return loadData(query -> platComponentParamMapper.selectList(query),
                PlatComponentParam::getComponentId, filterIds)
                .stream().map(a -> {
                    PlatformTypeComponentParam p = new PlatformTypeComponentParam();
                    BeanUtils.copyProperties(a, p);
                    return p;
                })
                .collect(Collectors.groupingBy(PlatformTypeComponentParam::getComponentId));
    }

    private <T> List<T> loadData(Function<LambdaQueryWrapper<T>, List<T>> func, SFunction<T, ?> getIdFunc, Long... filterIds) {
        Set<Long> ids = new HashSet<>();
        CollectionUtils.addAll(ids, filterIds);
        LambdaQueryWrapper<T> query = Wrappers.lambdaQuery();
        if (CollectionUtils.isNotEmpty(ids)) {
            query = query.in(getIdFunc, ids);
        }
        return func.apply(query);
    }

    private <T> void saveAsJson(Path dir, String name, List<T> data) throws IOException {
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        dir = dir.resolve(name);
        mapper.writeValue(dir.toFile(), data);
    }

    private void export(Path dir, OutputStream os) throws IOException {
        ZipUtil.zipFile(dir.toFile(), os, true);
        FileUtils.deleteDirectory(dir.toFile());
    }

}
