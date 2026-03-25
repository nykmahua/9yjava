package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.vire.code.scenario.common.entity.model.ResourceLayer;
import com.vire.code.scenario.common.entity.model.ResourceLayerGroup;
import com.vire.code.scenario.common.mapper.ResourceLayerGroupMapper;
import com.vire.code.scenario.common.mapper.ResourceLayerMapper;
import com.vire.code.scenario.common.service.IResourceLayerExchangeService;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

@Slf4j
@Service
public class ResourceLayerExchangeServiceImpl implements IResourceLayerExchangeService {

    @Autowired
    private ResourceLayerMapper resourceLayerMapper;

    @Autowired
    private ResourceLayerGroupMapper resourceLayerGroupMapper;

    @Override
    public void exportLayers(OutputStream os) throws IOException {
        List<ResourceLayerGroup> groups = getGroups();
        List<ResourceLayer> layers = getLayers();

        Path dir = Files.createTempDirectory("vire-");
        saveAsJson(dir, "groups.json", groups);
        saveAsJson(dir, "layers.json", layers);
        export(dir, os);

        FileUtils.deleteQuietly(dir.toFile());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importLayers(File file) throws IOException {
        Path dir = Files.createTempDirectory("vire-");
        ZipUtil.unzip(file, dir.toFile());

        Map<Long, Long> groupIdMap = importGroups(dir);
        importLayers(dir, groupIdMap);

        FileUtils.deleteQuietly(dir.toFile());
    }

    private Map<Long, Long> importGroups(Path dir) throws IOException {
        Map<Long, Long> groupIdMap = new HashMap<>(); // 旧ID和新ID哈希表

        Map<String, Long> dbAllGroups = getGroupNameIdMap();
        List<ResourceLayerGroup> groups = loadDataFromJson(dir, "groups.json", ResourceLayerGroup.class);

        for (ResourceLayerGroup group : groups) {
            String jsonGroupName = group.getName();
            Long jsonGroupId = group.getId();

            group.setUuid(IdUtil.uuid());

            Long currentGroupId = dbAllGroups.get(jsonGroupName);
            if (currentGroupId != null) {
                log.info("分组 {} 已存在，执行覆盖操作", jsonGroupName);
                group.setId(currentGroupId);
                resourceLayerGroupMapper.updateById(group);
                groupIdMap.put(jsonGroupId, currentGroupId);
            } else {
                group.setId(null);
                resourceLayerGroupMapper.insert(group);
                groupIdMap.put(jsonGroupId, group.getId());
            }
            log.info("分组 {} 已导入", jsonGroupName);
        }

        for (ResourceLayerGroup group : groups) {
            Long jsonParentGroupId = group.getParentId();
            if (jsonParentGroupId == null) {
                continue;
            }
            Long dbParentGroupId = groupIdMap.get(jsonParentGroupId);

            String jsonGroupName = group.getName();
            Long jsonGroupId = group.getId();
            Long dbGroupId = groupIdMap.get(jsonGroupId);
            if (dbGroupId == null) {
                log.info("数据库组ID不存在，已跳过");
                continue;
            }

            if (dbParentGroupId == null) {
                log.info("数据库父级组ID不存在，已跳过");
                continue;
            }

            if (jsonParentGroupId.equals(dbParentGroupId)) {
                continue;
            }

            ResourceLayerGroup updateGroup = new ResourceLayerGroup();
            updateGroup.setId(dbGroupId);
            updateGroup.setParentId(dbParentGroupId);
            resourceLayerGroupMapper.updateById(updateGroup);

            log.info("分组 {} 父级ID已修正({}=>{})", jsonGroupName, jsonParentGroupId, dbParentGroupId);
        }

        return groupIdMap;
    }

    private void importLayers(Path dir, Map<Long, Long> groupIdMap) throws IOException {
        Map<String, Long> dbAllLayers = getLayerNameIdMap();
        List<ResourceLayer> jsonLayers = loadDataFromJson(dir, "layers.json", ResourceLayer.class);

        for (ResourceLayer layer : jsonLayers) {
            Long jsonGroupId = layer.getGroupId();
            if (jsonGroupId == null) {
                log.info("JSON中组ID不存在，已跳过");
                continue;
            }

            Long dbGroupId = groupIdMap.get(jsonGroupId);
            if (dbGroupId == null) {
                log.info("数据库组ID不存在，已跳过");
                continue;
            }
            layer.setGroupId(dbGroupId);

            String jsonLayerName = layer.getName();
            Long dbLayerId = dbAllLayers.get(jsonLayerName);
            if (dbLayerId != null) {
                log.info("图层 {} 已存在，执行覆盖操作", jsonLayerName);
                layer.setId(dbLayerId);
                resourceLayerMapper.updateById(layer);
            } else {
                layer.setId(null);
                resourceLayerMapper.insert(layer);
            }
            log.info("图层 {} 已导入", jsonLayerName);
        }
    }

    private List<ResourceLayerGroup> getGroups(Long... filterIds) {
        return loadDataFromDB(query -> resourceLayerGroupMapper.selectList(query),
                ResourceLayerGroup::getId, filterIds);
    }

    private Map<String, Long> getGroupNameIdMap() {
        List<ResourceLayerGroup> groups = resourceLayerGroupMapper.selectList(Wrappers.<ResourceLayerGroup>lambdaQuery()
                .select(ResourceLayerGroup::getId, ResourceLayerGroup::getName));
        Map<String, Long> groupIdMap = new HashMap<>();
        for (ResourceLayerGroup group : groups) {
            groupIdMap.put(group.getName(), group.getId());
        }
        return groupIdMap;
    }

    private List<ResourceLayer> getLayers(Long... filterIds) {
        return loadDataFromDB(query -> resourceLayerMapper.selectList(query),
                ResourceLayer::getId, filterIds);
    }

    private Map<String, Long> getLayerNameIdMap() {
        List<ResourceLayer> layers = resourceLayerMapper.selectList(Wrappers.<ResourceLayer>lambdaQuery()
                .select(ResourceLayer::getId, ResourceLayer::getName));
        Map<String, Long> layerIdMap = new HashMap<>();
        for (ResourceLayer layer : layers) {
            layerIdMap.put(layer.getName(), layer.getId());
        }
        return layerIdMap;
    }

    private <T> List<T> loadDataFromDB(Function<LambdaQueryWrapper<T>, List<T>> func, SFunction<T, ?> getIdFunc, Long... filterIds) {
        Set<Long> ids = new HashSet<>();
        CollectionUtils.addAll(ids, filterIds);
        LambdaQueryWrapper<T> query = Wrappers.lambdaQuery();
        if (CollectionUtils.isNotEmpty(ids)) {
            query = query.in(getIdFunc, ids);
        }
        return func.apply(query);
    }

    private <T> List<T> loadDataFromJson(Path dir, String path, Class<T> clz) throws IOException {
        Path jsonPath = dir.resolve(path);
        if (!Files.exists(jsonPath)) {
            log.warn("File {} does not exist", jsonPath);
            return Collections.emptyList();
        }
        ObjectMapper mapper = new ObjectMapper();
        CollectionType collectionType = mapper.getTypeFactory().constructCollectionType(List.class, clz);
        return mapper.readValue(jsonPath.toFile(), collectionType);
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




