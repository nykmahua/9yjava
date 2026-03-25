package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.IModelExchangeService;
import com.vire.code.scenario.module.service.IPlatComponentInternalLinkService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.ZipUtil;
import com.vire.code.scenario.module.utils.exchange.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ModelExchangeServiceImpl implements IModelExchangeService {

    @Autowired
    private ModelTypeMapper modelTypeMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ModelParamMapper modelParamMapper;

    @Autowired
    private PlatCategoryMapper platCategoryMapper;

    @Autowired
    private PlatTypeMapper platTypeMapper;

    @Autowired
    private PlatParamMapper platParamMapper;

    @Autowired
    private PlatComponentMapper platComponentMapper;

    @Autowired
    private PlatComponentParamMapper platComponentParamMapper;

    @Autowired
    private IPlatComponentInternalLinkService platComponentInternalLinkService;

    @Override
    public void exportAll(OutputStream os) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportComponentGroups(dir);
        exportComponents(dir);
        exportPlatformCategories(dir);
        exportPlatformTypes(dir);
        export(dir, os);
        FileUtils.deleteQuietly(dir.toFile());
    }

    @Override
    public void exportComponentGroups(OutputStream os, Long... filterIds) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportComponentGroups(dir, filterIds);
        export(dir, os);
        FileUtils.deleteQuietly(dir.toFile());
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
        FileUtils.deleteQuietly(dir.toFile());
    }

    private void exportComponents(Path dir, Long... filterIds) throws IOException {
        List<Component> components = getComponents(filterIds);
        Map<Long, List<ComponentParam>> componentParams = getComponentParams(filterIds);
        components.forEach(component -> component.setParams(componentParams.get(component.getId())));
        saveAsJson(dir, "components.json", components);
    }

    @Override
    public void exportPlatformCategories(OutputStream os, Long... filterIds) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportPlatformCategories(dir, filterIds);
        export(dir, os);
        FileUtils.deleteQuietly(dir.toFile());
    }

    private void exportPlatformCategories(Path dir, Long... filterIds) throws IOException {
        List<PlatformTypeCategory> categories = getPlatformTypeCategories(filterIds);
        saveAsJson(dir, "platform-categories.json", categories);
    }

    @Override
    public void exportPlatformTypes(OutputStream os, Long... filterIds) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        exportPlatformTypes(dir, filterIds);
        export(dir, os);
        FileUtils.deleteQuietly(dir.toFile());
    }

    private void exportPlatformTypes(Path dir, Long... filterIds) throws IOException {
        List<PlatformType> platformTypes = getPlatformTypes(filterIds);
        Map<Long, List<PlatformTypeParam>> platformTypeParams = getPlatformTypeParams(filterIds);
        Map<Long, List<PlatformTypeComponent>> platformTypeComponents = getPlatformTypeComponents(filterIds);

        List<Long> platformTypeIdList = CollUtils.mapToList(platformTypes, PlatformType::getId);
        Map<Long, List<PlatComponentInternalLink>> internalLinkMap = platComponentInternalLinkService.selectMapByPlatTypeId(platformTypeIdList);

        Set<Long> platformTypeComponentIds = new HashSet<>();
        platformTypeComponents.forEach((k, v) -> {
            for (PlatformTypeComponent c : v) {
                platformTypeComponentIds.add(c.getId());
            }
        });
        Map<Long, List<PlatformTypeComponentParam>> platformTypeComponentParams =
                getPlatformTypeComponentParams(platformTypeComponentIds.toArray(new Long[0]));

        platformTypeComponents.forEach((k, v) -> {
            List<PlatComponentInternalLink> platComponentInternalLinks = internalLinkMap.get(k);
            Map<Long, List<PlatComponentInternalLink>> componentInternalLinkMap = CollUtils.groupBy(platComponentInternalLinks, PlatComponentInternalLink::getComponentId);
            for (PlatformTypeComponent c : v) {
                c.setParams(platformTypeComponentParams.get(c.getId()));
                if (componentInternalLinkMap.containsKey(c.getId())) {
                    List<PlatComponentInternalLink> componentInternalLinks = componentInternalLinkMap.get(c.getId());
                    List<PlatformTypeComponentInternalLink> links = BeanUtil.copyToList(componentInternalLinks, PlatformTypeComponentInternalLink.class);
                    c.setPlatformTypeComponentInternalLinks(links);
                }
            }
        });

        for (PlatformType platformType : platformTypes) {
            platformType.setParams(platformTypeParams.get(platformType.getId()));
            platformType.setComponents(platformTypeComponents.get(platformType.getId()));
        }

        saveAsJson(dir, "platform-types.json", platformTypes);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importAll(InputStream is) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        importFromZip(dir, is);

        Map<Long, Long> componentGroupIdMap = new HashMap<>();
        importComponentGroups(dir, componentGroupIdMap);

        Map<Long, Long> platformCategoryIdMap = new HashMap<>();
        importPlatformTypeCategories(dir, platformCategoryIdMap);

        Map<Long, Long> componentIdMap = new HashMap<>();

        importComponents(dir, componentGroupIdMap, componentIdMap);

        Map<Long, Long> platformTypeIdMap = new HashMap<>();
        importPlatformTypes(dir, platformCategoryIdMap, componentIdMap, platformTypeIdMap);

        FileUtils.deleteQuietly(dir.toFile());
    }

    private void importComponentGroups(Path dir, Map<Long, Long> idMap) {
        List<ComponentGroup> componentGroups = readFromJson(dir, "component-groups.json", ComponentGroup.class);

        Map<String, Long> dbNameIdMap = new HashMap<>();
        List<ModelType> dbGroups = modelTypeMapper.selectList(Wrappers.<ModelType>lambdaQuery()
                .select(ModelType::getId, ModelType::getName));
        for (ModelType group : dbGroups) {
            dbNameIdMap.put(group.getName(), group.getId());
        }

        for (ComponentGroup componentGroup : componentGroups) {
            ModelType modelType = new ModelType();
            BeanUtils.copyProperties(componentGroup, modelType);

            Long id = dbNameIdMap.get(modelType.getName());
            if (id != null) {
                modelType.setId(id);
                modelTypeMapper.updateById(modelType);
                idMap.put(componentGroup.getId(), id);
            } else {
                modelType.setId(null);
                modelTypeMapper.insert(modelType);
                idMap.put(componentGroup.getId(), modelType.getId());
            }
        }
    }

    private void importPlatformTypeCategories(Path dir, Map<Long, Long> idMap) {
        List<PlatformTypeCategory> categories = readFromJson(dir, "platform-categories.json", PlatformTypeCategory.class);

        Map<String, Long> dbNameIdMap = new HashMap<>();
        List<PlatCategory> dbCategories = platCategoryMapper.selectList(Wrappers.<PlatCategory>lambdaQuery()
                .select(PlatCategory::getId, PlatCategory::getName));
        for (PlatCategory category : dbCategories) {
            dbNameIdMap.put(category.getName(), category.getId());
        }

        for (PlatformTypeCategory category : categories) {
            PlatCategory platCategory = new PlatCategory();
            BeanUtils.copyProperties(category, platCategory);

            Long id = dbNameIdMap.get(platCategory.getName());
            if (id != null) {
                platCategory.setId(id);
                platCategoryMapper.updateById(platCategory);
                idMap.put(platCategory.getId(), id);
            } else {
                platCategory.setId(null);
                platCategoryMapper.insert(platCategory);
                idMap.put(platCategory.getId(), platCategory.getId());
            }
        }

        // 修正 parentId
        for (PlatformTypeCategory category : categories) {
            Long jsonId = category.getId();
            Long jsonParentId = category.getParentId();
            if (jsonId == null || jsonParentId == null) {
                continue;
            }

            Long dbId = idMap.get(jsonId);
            Long dbParentId = idMap.get(jsonParentId);
            if (dbId == null || dbParentId == null || Objects.equals(jsonParentId, dbParentId)) {
                continue;
            }

            PlatCategory updateCategory = new PlatCategory();
            updateCategory.setId(dbId);
            updateCategory.setParentId(dbParentId);
            platCategoryMapper.updateById(updateCategory);
        }
    }

    private void importComponents(Path dir, Map<Long, Long> componentGroupIdMap, Map<Long, Long> idMap) {
        List<Component> components = readFromJson(dir, "components.json", Component.class);

        Map<String, Long> dbNameIdMap = new HashMap<>();
        List<Model> dbComponents = modelMapper.selectList(Wrappers.<Model>lambdaQuery()
                .select(Model::getId, Model::getName));
        for (Model component : dbComponents) {
            dbNameIdMap.put(component.getName(), component.getId());
        }

        for (Component component : components) {
            Model model = new Model();
            BeanUtils.copyProperties(component, model);

            Long id = dbNameIdMap.get(component.getName());
            if (id != null) {
                model.setId(id);
                modelMapper.updateById(model);
                idMap.put(component.getId(), id);
            } else {
                model.setId(null);
                modelMapper.insert(model);
                idMap.put(component.getId(), model.getId());
            }

            importComponentParams(component.getParams(), idMap);
        }

        // 修正 typeId, templateId
        for (Component component : components) {
            Long jsonId = component.getId();
            Long jsonTypeId = component.getTypeId();
            Long jsonTemplateId = component.getTemplateId();
            if (jsonId == null || (jsonTypeId == null && jsonTemplateId == null)) {
                continue;
            }

            Long dbId = idMap.get(jsonId);
            Long dbTypeId = componentGroupIdMap.get(jsonTypeId);
            Long dbTemplateId = componentGroupIdMap.get(jsonTemplateId);
            if (dbId == null || (dbTypeId == null && dbTemplateId == null) ||
                    (Objects.equals(dbTypeId, jsonTypeId) && Objects.equals(dbTemplateId, jsonTemplateId))) {
                continue;
            }

            Model model = new Model();
            model.setId(dbId);
            model.setTypeId(dbTypeId);
            model.setTemplateId(dbTemplateId);
            modelMapper.updateById(model);
        }
    }

    private void importComponentParams(List<ComponentParam> params, Map<Long, Long> componentIdMap) {
        if (params == null || params.isEmpty()) {
            return;
        }

        Map<String, Long> dbNameIdMap = new HashMap<>();
        List<ModelParam> dbComponentParams = modelParamMapper.selectList(Wrappers.<ModelParam>lambdaQuery()
                .select(ModelParam::getId, ModelParam::getName)
                .eq(ModelParam::getModelId, componentIdMap.get(params.get(0).getModelId())));
        for (ModelParam componentParam : dbComponentParams) {
            dbNameIdMap.put(componentParam.getName(), componentParam.getId());
        }

        Map<Long, Long> idMap = new HashMap<>();
        for (ComponentParam param : params) {
            ModelParam modelParam = new ModelParam();
            BeanUtils.copyProperties(param, modelParam);

            Long id = dbNameIdMap.get(modelParam.getName());
            if (id != null) {
                modelParam.setId(id);
                modelParamMapper.updateById(modelParam);
                idMap.put(param.getId(), id);
            } else {
                modelParam.setId(null);
                modelParamMapper.insert(modelParam);
                idMap.put(param.getId(), modelParam.getId());
            }
        }

        // 修正 modelId
        for (ComponentParam param : params) {
            Long jsonId = param.getId();
            Long jsonModelId = param.getModelId();
            if (jsonId == null || jsonModelId == null) {
                continue;
            }

            Long dbId = idMap.get(jsonId);
            Long dbModelId = componentIdMap.get(jsonModelId);
            if (dbId == null || dbModelId == null || Objects.equals(jsonModelId, dbModelId)) {
                continue;
            }

            ModelParam modelParam = new ModelParam();
            modelParam.setId(dbId);
            modelParam.setModelId(dbModelId);
            modelParamMapper.updateById(modelParam);
        }
    }

    private void importPlatformTypes(Path dir,
                                     Map<Long, Long> platformCategoryIdMap,
                                     Map<Long, Long> componentIdMap,
                                     Map<Long, Long> idMap) {
        List<PlatformType> platformTypes = readFromJson(dir, "platform-types.json", PlatformType.class);

        Map<String, Long> dbNameIdMap = new HashMap<>();
        List<PlatType> dbPlatTypes = platTypeMapper.selectList(Wrappers.<PlatType>lambdaQuery()
                .select(PlatType::getId, PlatType::getName));
        for (PlatType platType : dbPlatTypes) {
            dbNameIdMap.put(platType.getName(), platType.getId());
        }

        for (PlatformType platformType : platformTypes) {
            PlatType platType = new PlatType();
            BeanUtils.copyProperties(platformType, platType);

            Long id = dbNameIdMap.get(platformType.getName());
            if (id != null) {
                platType.setId(id);
                platTypeMapper.updateById(platType);
                idMap.put(platformType.getId(), id);
            } else {
                platType.setId(null);
                platTypeMapper.insert(platType);
                idMap.put(platformType.getId(), platType.getId());
            }

            importPlatformTypeComponents(platformType.getComponents(), componentIdMap, idMap);
            importPlatformTypeParams(platformType.getParams(), idMap);
        }


        // 修正 categoryId, templateId, parentId
        for (PlatformType platformType : platformTypes) {
            Long jsonId = platformType.getId();
            Long jsonCategoryId = platformType.getCategoryId();
            Long jsonTemplateId = platformType.getTemplateId();
            Long jsonParentId = platformType.getParentId();
            if (jsonId == null || (jsonCategoryId == null && jsonTemplateId == null && jsonParentId == null)) {
                continue;
            }

            Long dbId = idMap.get(jsonId);
            Long dbCategoryId = platformCategoryIdMap.get(jsonCategoryId);
            Long dbTemplateId = idMap.get(jsonTemplateId);
            Long dbParentId = idMap.get(jsonParentId);
            if (dbId == null ||
                    (dbCategoryId == null && dbTemplateId == null && dbParentId == null) ||
                    (Objects.equals(dbCategoryId, jsonCategoryId) && Objects.equals(dbTemplateId, jsonTemplateId) &&
                            Objects.equals(dbParentId, jsonParentId))) {
                continue;
            }

            PlatType platType = new PlatType();
            platType.setId(dbId);
            platType.setCategoryId(dbCategoryId);
            platType.setTemplateId(dbTemplateId);
            platType.setParentId(dbParentId);
            platTypeMapper.updateById(platType);
        }
    }

    private void importPlatformTypeComponents(List<PlatformTypeComponent> components,
                                              Map<Long, Long> componentIdMap,
                                              Map<Long, Long> platformIdMap) {
        if (components == null || components.isEmpty()) {
            return;
        }

        Map<String, Long> dbNameIdMap = new HashMap<>();
        Long platformTypeId = platformIdMap.get(components.get(0).getPlatTypeId());
        List<PlatComponent> dbPlatComponents = platComponentMapper.selectList(Wrappers.<PlatComponent>lambdaQuery()
                .select(PlatComponent::getId, PlatComponent::getName)
                .eq(PlatComponent::getPlatTypeId, platformTypeId));
        for (PlatComponent component : dbPlatComponents) {
            dbNameIdMap.put(component.getName(), component.getId());
        }

        Map<Long, Long> idMap = new HashMap<>();
        for (PlatformTypeComponent pc : components) {
            PlatComponent component = new PlatComponent();
            BeanUtils.copyProperties(pc, component);

            Long id = dbNameIdMap.get(component.getName());
            if (id != null) {
                component.setId(id);
                platComponentMapper.updateById(component);
                idMap.put(pc.getId(), id);
            } else {
                component.setId(null);
                platComponentMapper.insert(component);
                idMap.put(pc.getId(), component.getId());
            }

            importPlatformTypeComponentParams(pc.getParams(), idMap);
        }

        // 修正 platTypeId 和 componentId
        for (PlatformTypeComponent c : components) {
            Long jsonId = c.getId();
            Long jsonPlatTypeId = c.getPlatTypeId();
            Long jsonComponentId = c.getComponentId();
            if (jsonId == null || (jsonPlatTypeId == null && jsonComponentId == null)) {
                continue;
            }

            Long dbId = idMap.get(jsonId);
            Long dbPlatTypeId = platformIdMap.get(jsonPlatTypeId);
            Long dbComponentId = componentIdMap.get(jsonComponentId);

            importPlatformTypeComponentInternalLink(c.getPlatformTypeComponentInternalLinks(),dbId,platformTypeId,idMap);

            if (dbId == null || (dbPlatTypeId == null && dbComponentId == null) ||
                    (Objects.equals(dbPlatTypeId, jsonPlatTypeId) && Objects.equals(dbComponentId, jsonComponentId))) {
                continue;
            }

            PlatComponent component = new PlatComponent();
            component.setId(dbId);
            component.setPlatTypeId(dbPlatTypeId);
            component.setComponentId(dbComponentId);
            platComponentMapper.updateById(component);

        }
    }

    private void importPlatformTypeComponentInternalLink(List<PlatformTypeComponentInternalLink> platformTypeComponentInternalLinks, Long componentId, Long platTypeId,Map<Long, Long> idMap) {
        if (CollUtils.isEmpty(platformTypeComponentInternalLinks)) {
            return;
        }
        List<PlatComponentInternalLink> saveList = new ArrayList<>();
        PlatComponentInternalLink platComponentInternalLink;
        for (PlatformTypeComponentInternalLink componentInternalLink : platformTypeComponentInternalLinks) {
            platComponentInternalLink = new PlatComponentInternalLink();
            saveList.add(platComponentInternalLink);
            platComponentInternalLink.setPlatTypeId(platTypeId);
            platComponentInternalLink.setComponentId(componentId);
            platComponentInternalLink.setInternalLinkComponentId(idMap.get(componentInternalLink.getInternalLinkComponentId()));
            platComponentInternalLink.setInternalLinkComponentName(componentInternalLink.getInternalLinkComponentName());
            platComponentInternalLink.setCreateTime(LocalDateTime.now());
        }
        platComponentInternalLinkService.saveBatch(saveList);
    }

    private void importPlatformTypeComponentParams(List<PlatformTypeComponentParam> params,
                                                   Map<Long, Long> platformComponentIdMap) {
        if (params == null || params.isEmpty()) {
            return;
        }

        Map<String, Long> dbNameIdMap = new HashMap<>();
        List<PlatComponentParam> dbPlatComponentParams = platComponentParamMapper.selectList(Wrappers.<PlatComponentParam>lambdaQuery()
                .select(PlatComponentParam::getId, PlatComponentParam::getName)
                .eq(PlatComponentParam::getComponentId, platformComponentIdMap.get(params.get(0).getComponentId())));
        for (PlatComponentParam param : dbPlatComponentParams) {
            dbNameIdMap.put(param.getName(), param.getId());
        }

        Map<Long, Long> idMap = new HashMap<>();
        for (PlatformTypeComponentParam param : params) {
            PlatComponentParam platComponentParam = new PlatComponentParam();
            BeanUtils.copyProperties(param, platComponentParam);

            Long id = dbNameIdMap.get(platComponentParam.getName());
            if (id != null) {
                platComponentParam.setId(id);
                platComponentParamMapper.updateById(platComponentParam);
                idMap.put(param.getId(), id);
            } else {
                platComponentParam.setId(null);
                platComponentParamMapper.insert(platComponentParam);
                idMap.put(param.getId(), platComponentParam.getId());
            }
        }

        // 修正 componentId
        for (PlatformTypeComponentParam param : params) {
            Long jsonId = param.getId();
            Long jsonComponentId = param.getComponentId();
            if (jsonId == null || jsonComponentId == null) {
                continue;
            }

            Long dbId = idMap.get(jsonId);
            Long dbComponentId = platformComponentIdMap.get(jsonComponentId);
            if (dbId == null || dbComponentId == null || Objects.equals(dbComponentId, jsonComponentId)) {
                continue;
            }

            PlatComponentParam platformTypeComponentParam = new PlatComponentParam();
            platformTypeComponentParam.setId(dbId);
            platformTypeComponentParam.setComponentId(dbComponentId);
            platComponentParamMapper.updateById(platformTypeComponentParam);
        }
    }

    private void importPlatformTypeParams(List<PlatformTypeParam> params, Map<Long, Long> platformIdMap) {
        if (params == null || params.isEmpty()) {
            return;
        }

        Map<String, Long> dbNameIdMap = new HashMap<>();
        List<PlatParam> dbPlatParams = platParamMapper.selectList(Wrappers.<PlatParam>lambdaQuery()
                .select(PlatParam::getId, PlatParam::getName)
                .eq(PlatParam::getPlatTypeId, platformIdMap.get(params.get(0).getPlatTypeId()))
        );
        for (PlatParam platParam : dbPlatParams) {
            dbNameIdMap.put(platParam.getName(), platParam.getId());
        }

        Map<Long, Long> idMap = new HashMap<>();
        for (PlatformTypeParam param : params) {
            PlatParam platParam = new PlatParam();
            BeanUtils.copyProperties(param, platParam);

            Long id = dbNameIdMap.get(platParam.getName());
            if (id != null) {
                platParam.setId(id);
                platParamMapper.updateById(platParam);
                idMap.put(param.getId(), id);
            } else {
                platParam.setId(null);
                platParamMapper.insert(platParam);
                idMap.put(param.getId(), platParam.getId());
            }
        }

        // 修正 platTypeId
        for (PlatformTypeParam param : params) {
            Long jsonId = param.getId();
            if (jsonId == null) {
                continue;
            }
            Long jsonPlatTypeId = param.getPlatTypeId();
            if (jsonPlatTypeId == null) {
                continue;
            }

            Long dbId = idMap.get(jsonId);
            Long dbPlatTypeId = platformIdMap.get(jsonPlatTypeId);
            if (dbId == null || dbPlatTypeId == null || dbPlatTypeId.equals(jsonPlatTypeId)) {
                continue;
            }

            PlatParam platParam = new PlatParam();
            platParam.setId(dbId);
            platParam.setPlatTypeId(dbPlatTypeId);
            platParamMapper.updateById(platParam);
        }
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

    private List<PlatformTypeCategory> getPlatformTypeCategories(Long... filterIds) {
        return loadData(query -> platCategoryMapper.selectList(query),
                PlatCategory::getId, filterIds)
                .stream().map(a -> {
                    PlatformTypeCategory c = new PlatformTypeCategory();
                    BeanUtils.copyProperties(a, c);
                    return c;
                }).collect(Collectors.toList());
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

    private <T> List<T> readFromJson(Path dir, String name, Class<T> clz) {
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        dir = dir.resolve(name);
        try {
            CollectionType collectionType = mapper.getTypeFactory().constructCollectionType(List.class, clz);
            return mapper.readValue(dir.toFile(), collectionType);
        } catch (IOException e) {
            log.error("反序列化失败", e);
            throw new ServiceException("反序列化失败");
        }
    }

    private void export(Path dir, OutputStream os) throws IOException {
        ZipUtil.zipFile(dir.toFile(), os, true);
        FileUtils.deleteDirectory(dir.toFile());
    }

    private void importFromZip(Path dir, InputStream is) {
        ZipUtil.unzip(is, dir.toFile());
    }

}
