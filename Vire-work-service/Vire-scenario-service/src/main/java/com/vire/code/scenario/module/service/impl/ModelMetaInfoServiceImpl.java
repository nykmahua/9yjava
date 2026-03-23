package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.google.common.collect.Lists;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.scenario.module.entity.convert.IModelMetaInfoConvert;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoAddForm;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoQueryForm;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoSearchForm;
import com.vire.code.scenario.module.entity.form.ResourceUpdateForm;
import com.vire.code.scenario.module.entity.model.ModelMetaInfo;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.entity.vo.ModelMetaInfoVo;
import com.vire.code.scenario.module.enums.ResourceTypeEnum;
import com.vire.code.scenario.module.mapper.ModelMetaInfoMapper;
import com.vire.code.scenario.module.service.IModelMetaInfoService;
import com.vire.code.scenario.module.service.IResourceService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 11:03
 */
@Service
public class ModelMetaInfoServiceImpl extends ServiceImpl<ModelMetaInfoMapper, ModelMetaInfo> implements IModelMetaInfoService {

    @Autowired
    private IModelMetaInfoConvert modelMetaInfoConvert;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Override
    public void save(ModelMetaInfoAddForm addForm) {
        ModelMetaInfo modelMetaInfo = modelMetaInfoConvert.toEntity(addForm);
        // 存储资源名
        Long imageResourceId = addForm.getImageResourceId();
        if (Objects.nonNull(imageResourceId)) {
            Resource imageResource = resourceService.getById(imageResourceId);
            if (Objects.nonNull(imageResource)) {
                modelMetaInfo.setImageResource(imageResource.getName());
            }
        }
        Long threeResourceId = addForm.getThreeResourceId();
        if (Objects.nonNull(threeResourceId)) {
            Resource threeResource = resourceService.getById(threeResourceId);
            if (Objects.nonNull(threeResource)) {
                modelMetaInfo.setThreeResource(threeResource.getName());
            }
        }
        String module = addForm.getModule();
        List<ModelMetaInfo> list = list(new LambdaQueryWrapper<ModelMetaInfo>()
                .eq(ModelMetaInfo::getModule, module));
        if (CollectionUtil.isNotEmpty(list)) {
            updateById(modelMetaInfo);
        } else {
            // 新增
            save(modelMetaInfo);
        }
        if (Objects.nonNull(threeResourceId)) {
            // 更新资源的信息
            ResourceUpdateForm resourceUpdateForm = addForm.toResourceUpdate();
            resourceService.updateThreeDimensionInfo(resourceUpdateForm);
        }
    }

    @Override
    public ResultPage<ModelMetaInfoVo> search(ModelMetaInfoSearchForm searchForm) {
        LambdaQueryWrapper<ModelMetaInfo> searchWrapper = new LambdaQueryWrapper<ModelMetaInfo>().orderByDesc(ModelMetaInfo::getUpdatedTime);
        String keyword = searchForm.getKeyword();
        if (StringUtils.isNotBlank(keyword)) {
            searchWrapper.like(ModelMetaInfo::getModule, keyword.trim());
        }
        Page<ModelMetaInfo> page = page(searchForm.page(ModelMetaInfo.class), searchWrapper);
        List<ModelMetaInfo> records = page.getRecords();
        ResultPage<ModelMetaInfoVo> result = ResultPage.fromPage(page, ModelMetaInfoVo.class);
        if (CollectionUtil.isEmpty(records)) {
            return result;
        }
        result.setData(modelMetaInfoConvert.toVoList(records));
        return result;
    }

    @Override
    public Map<String, ModelMetaInfoVo> listByModuleNameList(List<ModelMetaInfoQueryForm> queryForms) {
        Set<String> modules = new HashSet<>();
        Map<String, String> moduleIconMap = new HashMap<>();
        for (ModelMetaInfoQueryForm form : queryForms) {
            // 查询模型关联的资源库
            modules.add(form.getModule());
            moduleIconMap.put(form.getModule(), form.getIcon());
        }
        if (CollectionUtil.isEmpty(modules)) {
            return Collections.emptyMap();
        }
        List<ModelMetaInfo> list = list(new LambdaQueryWrapper<ModelMetaInfo>().in(ModelMetaInfo::getModule, modules));
        return convertToVo(moduleIconMap, list).stream().collect(Collectors.toMap(ModelMetaInfoVo::getModule, a -> a));
    }

    /**
     * 补充原配置信息
     *
     * @param moduleIconMap
     * @param list
     * @return
     */
    private List<ModelMetaInfoVo> convertToVo(Map<String, String> moduleIconMap, List<ModelMetaInfo> list) {
        HashSet<String> threeResourceNameSet = new HashSet<>();
        HashSet<String> imageResourceNameSet = new HashSet<>();
        for (ModelMetaInfo metaInfo : list) {
            String imageResourceName = metaInfo.getImageResource();
            if (StringUtils.isNotBlank(imageResourceName)) {
                imageResourceNameSet.add(imageResourceName);
            }
            String threeResource = metaInfo.getThreeResource();
            if (StringUtils.isNotBlank(threeResource)) {
                threeResourceNameSet.add(threeResource);
            }
        }
        Map<String, Resource> threeResourceInfoMap = new HashMap<>();
        Map<String, Resource> imageResourceInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(threeResourceNameSet)) {
            threeResourceInfoMap.putAll(resourceService.list(
                    new LambdaQueryWrapper<Resource>()
                            .eq(Resource::getType, ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode())
                            .eq(Resource::getIsDelete, CommonConstants.FALSE)
                            .in(Resource::getName, threeResourceNameSet))
                    .parallelStream().collect(Collectors.toMap(Resource::getName, a -> a, (a1, a2) -> a2)));
        }
        if (CollectionUtil.isNotEmpty(imageResourceNameSet)) {
            imageResourceInfoMap.putAll(resourceService.list(
                            new LambdaQueryWrapper<Resource>()
                                    .eq(Resource::getType, ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode())
                                    .eq(Resource::getIsDelete, CommonConstants.FALSE)
                                    .in(Resource::getName, imageResourceNameSet))
                    .parallelStream().collect(Collectors.toMap(Resource::getName, a -> a, (a1, a2) -> a2)));
        }
        Set<Long> fileIds = new HashSet<>();
        if (CollectionUtil.isNotEmpty(threeResourceInfoMap)) {
            fileIds.addAll(threeResourceInfoMap.values().stream().map(Resource::getFileId).filter(Objects::nonNull).collect(Collectors.toSet()));
        }
        if (CollectionUtil.isNotEmpty(imageResourceInfoMap)) {
            fileIds.addAll(imageResourceInfoMap.values().stream().map(Resource::getFileId).filter(Objects::nonNull).collect(Collectors.toSet()));
        }
        Map<String, JsonNode> fileInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(fileIds)) {
            // 分批
            List<List<Long>> partition = Lists.partition(new ArrayList<>(fileIds), 300);
            for (List<Long> splitFileIds : partition) {
                // 获取三维模型的名称
                MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
                fileInfoGetRequest.setIds(splitFileIds);

                JsonNode resultJsonNode = ResultHandleUtil.handle(() -> minioFeignClient.infos(fileInfoGetRequest), "获取文件信息失败");
                ArrayNode array = (ArrayNode) resultJsonNode;
                if (!array.isEmpty()) {
                    for (JsonNode fileCommonNode : array) {
                        long fileId = fileCommonNode.get("id").asLong();
                        fileInfoMap.put(fileId + "", fileCommonNode);
                    }
                }
            }
        }

        return list.stream()
                .map(modelMetaInfoConvert::toVo)
                .peek(metaInfo -> {
                    // 封面
                    String imageResourceName = metaInfo.getImageResource();
                    if (StringUtils.isNotBlank(imageResourceName)) {
                        Resource imageResource = imageResourceInfoMap.get(imageResourceName);
                        if (Objects.nonNull(imageResource)) {
                            metaInfo.setImageResourceId(imageResource.getId());
                            Long fileId = imageResource.getFileId();
                            metaInfo.setImageResourceFileId(fileId);
                            if (Objects.nonNull(fileId)) {
                                JsonNode node = fileInfoMap.get(fileId.toString());
                                if (Objects.nonNull(node) && !node.isNull()) {
                                    String fileUrl = node.get("fileUrl").asText();
                                    metaInfo.setImageResourceUrl(fileUrl);
                                    String originalName = node.get("originalName").asText();
                                    metaInfo.setImageResourceFileName(originalName);
                                }
                            }
                        }
                    }
                    // 三维模型
                    String threeResourceName = metaInfo.getThreeResource();
                    if (StringUtils.isNotBlank(threeResourceName)) {
                        Resource threeDimensionResource = threeResourceInfoMap.get(threeResourceName);
                        if (Objects.nonNull(threeDimensionResource)) {
                            metaInfo.setThreeResourceId(threeDimensionResource.getId());
                            fillThreeDimensionBaseInfo(metaInfo, threeDimensionResource);
                            Long threeDimensionFileId = threeDimensionResource.getFileId();
                            metaInfo.setThreeResourceFileId(threeDimensionFileId);
                            if (Objects.nonNull(threeDimensionFileId)) {
                                JsonNode node = fileInfoMap.get(threeDimensionFileId.toString());
                                if (Objects.nonNull(node) && !node.isNull()) {
                                    String fileUrl = node.get("fileUrl").asText();
                                    metaInfo.setThreeResourceUrl(fileUrl);
                                    String originalName = node.get("originalName").asText();
                                    metaInfo.setThreeResourceFileName(originalName);
                                }
                            }
                        }
                    }
                    // 无法从模型元数据中获取到三维模型URL
                    if (StringUtils.isBlank(metaInfo.getThreeResourceUrl())) {
                        // 模型元数据中配置的资源没有fileId，尝试从资源库中
                        String icon = moduleIconMap.get(metaInfo.getModule());
                        fillThreeDimensionFromIcon(metaInfo, icon);
                    }
                }).collect(Collectors.toList());
    }

    /**
     * 填充资源的基本信息至模型元数据
     * 基本信息:
     * adjustAngle 调整角度
     * azi  偏航角
     * pitch 俯仰角
     * roll 滚转角
     * x    x轴偏移
     * y    y轴偏移
     * z    z轴偏移
     *
     * @param metaInfo
     * @param threeDimensionResource
     */
    public static void fillThreeDimensionBaseInfo(ModelMetaInfoVo metaInfo, Resource threeDimensionResource) {
        metaInfo.setAdjustAngle(threeDimensionResource.getAdjustAngle());
        metaInfo.setAzi(threeDimensionResource.getAzi());
        metaInfo.setPitch(threeDimensionResource.getPitch());
        metaInfo.setRoll(threeDimensionResource.getRoll());
        if (StringUtils.isNotBlank(threeDimensionResource.getX())) {
            metaInfo.setX(new BigDecimal(threeDimensionResource.getX()));
        }
        if (StringUtils.isNotBlank(threeDimensionResource.getY())) {
            metaInfo.setY(new BigDecimal(threeDimensionResource.getY()));
        }
        if (StringUtils.isNotBlank(threeDimensionResource.getZ())) {
            metaInfo.setZ(new BigDecimal(threeDimensionResource.getZ()));
        }
        metaInfo.setScale(threeDimensionResource.getScale());
        metaInfo.setThumbnailFileId(threeDimensionResource.getThumbnailBase64());
    }

    /**
     * 根据icon获取默认的资源进行三维模型信息填充
     *
     * @param metaInfo
     * @param icon
     */
    private void fillThreeDimensionFromIcon(ModelMetaInfoVo metaInfo, String icon) {
        if (StringUtils.isNotBlank(icon)) {
            // 从资源库中找NAME等于icon的资源, 获取该资源对应的文件URL
            List<Resource> tmpList = resourceService.list(new LambdaQueryWrapper<Resource>()
                    .eq(Resource::getType, ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode())
                    .eq(Resource::getName, icon));
            if (CollectionUtil.isNotEmpty(tmpList)) {
                Resource threeDimensionResource = tmpList.get(0);
                if (Objects.nonNull(threeDimensionResource)) {
                    fillThreeDimensionBaseInfo(metaInfo, threeDimensionResource);

                    Long fileId = threeDimensionResource.getFileId();
                    if (Objects.nonNull(fileId)) {
                        Map<String, String> infoMap = ResultHandleUtil.handle(() -> {
                            return minioFeignClient.urls(fileId.toString());
                        }, "获取文件信息失败");
                        metaInfo.setThreeResourceUrl(infoMap.get(fileId.toString()));
                    }
                }
            }
        }
    }

    @Override
    public List<ModelMetaInfoVo> listAll() {
        List<ModelMetaInfo> list = list(new LambdaQueryWrapper<ModelMetaInfo>());
        return convertToVo(Collections.emptyMap(), list);
    }

    @Override
    public Map<String, ModelMetaInfoVo> infoMap(List<String> moduleNames) {
        if (CollectionUtil.isEmpty(moduleNames)) {
            return Collections.emptyMap();
        }
        List<ModelMetaInfo> modelMetaInfos = listByIds(moduleNames);
        List<ModelMetaInfoVo> modelMetaInfoVos = convertToVo(Collections.emptyMap(), modelMetaInfos);
        return modelMetaInfoVos.stream().collect(Collectors.toMap(ModelMetaInfoVo::getModule, a -> a, (a1, a2) -> a2));
    }

    @Override
    public void remove(String module) {
        remove(new LambdaQueryWrapper<ModelMetaInfo>().eq(ModelMetaInfo::getModule, module));
    }
}
