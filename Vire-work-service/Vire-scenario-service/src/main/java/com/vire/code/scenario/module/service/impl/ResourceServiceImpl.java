package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.form.UrlQueryRequest;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.entity.convert.IResourceConvert;
import com.vire.code.scenario.module.entity.form.ResourceAddForm;
import com.vire.code.scenario.module.entity.form.ResourceSearchForm;
import com.vire.code.scenario.module.entity.form.ResourceUpdateForm;
import com.vire.code.scenario.module.entity.form.literature.LiteratureUpdateRequest;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.entity.vo.Model3DCategoryNodeVo;
import com.vire.code.scenario.module.entity.vo.Model3DVo;
import com.vire.code.scenario.module.entity.vo.ResourceBatchAddResultDto;
import com.vire.code.scenario.module.entity.vo.ResourceVo;
import com.vire.code.scenario.module.entity.vo.literature.LiteratureRelevanceVO;
import com.vire.code.scenario.module.enums.ResourceTypeEnum;
import com.vire.code.scenario.module.mapper.ResourceMapper;
import com.vire.code.scenario.module.service.IModelLiteratureMapService;
import com.vire.code.scenario.module.service.IResourceService;
import com.vire.code.scenario.module.utils.EncryptUtil;
import com.vire.code.scenario.scenario.consts.Constants;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 18:59
 */
@Service
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource>
        implements IResourceService {

    private static final Logger log = LoggerFactory.getLogger(ResourceServiceImpl.class);

    @Autowired
    private IResourceConvert resourceConvert;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private IRecycleService recycleService;

    @Autowired
    @Lazy
    private IModelLiteratureMapService modelLiteratureMapService;

    @Autowired
    private XMinioClient xMinioClient;

    /**
     * @param addForm
     * @param userId
     * @return 重复的资源提示
     */
    @Override
    // 不加事务, 已提交的不会回滚
//    @Transactional(rollbackFor = Exception.class)
    public ResourceBatchAddResultDto addResource(ResourceAddForm addForm, Long userId) {
        ResourceBatchAddResultDto result = new ResourceBatchAddResultDto();

        Set<String> duplicateResourceName = new HashSet<>();
        List<String> messageDuplicateName = new ArrayList<>();
        Set<Long> duplicateIds = new HashSet<>();
        List<ResourceBatchAddResultDto.ResourceAddResultInfoVo> addList = new ArrayList<>();
        result.setAddList(addList);

        Integer resourceType = addForm.getType();
        MultipartFile[] fileList = addForm.getFile();
        for (MultipartFile file : fileList) {
            handleSingleFile(addForm, userId, duplicateResourceName, messageDuplicateName, duplicateIds, addList, resourceType, file);
        }
        // 处理重复的资源
        if (CollectionUtil.isNotEmpty(messageDuplicateName)) {
            StringBuilder builder = new StringBuilder("资源重复，[");
            int max = 7;
            if (messageDuplicateName.size() > max) {
                // 阶段加省略号
                messageDuplicateName = messageDuplicateName.subList(0, max);
                builder.append(String.join("，", messageDuplicateName)).append("...");
            } else {
                builder.append(String.join("，", messageDuplicateName));
            }
            builder.append("]");
            result.setDuplicateMessage(builder.toString());
        }
        result.setDuplicateIds(duplicateIds);
        return result;
    }

    private void handleSingleFile(ResourceAddForm addForm, Long userId, Set<String> duplicateResourceName,
                                  List<String> messageDuplicateName, Set<Long> duplicateIds,
                                  List<ResourceBatchAddResultDto.ResourceAddResultInfoVo> addList,
                                  Integer resourceType, MultipartFile file) {
        Resource resource = resourceConvert.toEntity(addForm);

        String originalFileName = file.getOriginalFilename();
        String suffix = getSuffixWithValidate(originalFileName, resourceType);

        String resourceName = PicUtil.getNameWithoutSuffix(originalFileName);
        if (duplicateResourceName.contains(resourceName)) {
            // 重复资源中已经包含了
            messageDuplicateName.add(originalFileName);
            return;
        }
        // 做名称校验
        Resource resourceExist = checkDuplicateName(resourceName, resourceType, addForm.getRandomId(),addForm.getBusinessId());
        if (Objects.nonNull(resourceExist)) {
            // 如果数据库已存在
            duplicateResourceName.add(resourceName);
            messageDuplicateName.add(originalFileName);
            duplicateIds.add(resourceExist.getId());
            return;
        }
        // 获取文件ID
        long fileId = dealResourceUpload(file, resourceType);
        // 补充实体信息
        resource.setName(resourceName);
        resource.setFileId(fileId);
        resource.setSuffix(suffix);
        resource.setCreatedBy(userId);
        resource.setUpdatedBy(userId);

        // 保存资源
        save(resource);

        addList.add(new ResourceBatchAddResultDto.ResourceAddResultInfoVo(resource.getId(), fileId));
    }

    private Long dealResourceUpload(MultipartFile file, Integer resourceType) {
        String errorMessage = "调用文件服务上传文件失败";
        MinioFileCommonVo resultData;
        if (ResourceTypeEnum.LITERATURE.getCode().equals(resourceType) ||
                ResourceTypeEnum.USER_UPLOADED_MATERIALS.getCode().equals(resourceType)) {
            // 文献类型，需要对文件进行加密
            resultData = ResultHandleUtil.handle(
                    () -> {
                        try {
                            InputStream inputStream = EncryptUtil.encryptInputStreamWithAes(file.getInputStream());
                            return minioFeignClient.addFileWithFileName(GlobalConst.MODEL_RESOURCE_BUCKET, file.getOriginalFilename(), inputStream);
                        } catch (IOException e) {
                            throw new ServiceException(e.getMessage());
                        }
                    }, errorMessage);
        } else {
            resultData = ResultHandleUtil.handle(
                    () -> minioFeignClient.addFile(GlobalConst.MODEL_RESOURCE_BUCKET, file),
                    errorMessage);
        }
        if (Objects.isNull(resultData)) {
            log.error(errorMessage + ", 返回数据为空");
            throw new ServiceException(errorMessage + ", 返回数据为空");
        }
        return resultData.getId();
    }

    private String getSuffixWithValidate(String originalFileName, Integer resourceType) {
        String suffix = "";
        if (Objects.equals(resourceType, ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode())) {
            suffix = PicUtil.isValidPicName(originalFileName);
        } else if (Objects.equals(resourceType, ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode())) {
            suffix = PicUtil.isValid3DModelName(originalFileName);
        } else {
            suffix = PicUtil.getSuffix(originalFileName);
        }
        return suffix;
    }

    @Override
    public Resource addSingleResource(ResourceAddForm addForm, Long userId) {
        Integer resourceType = addForm.getType();
        MultipartFile file = addForm.getFile()[0];
        Resource resource = resourceConvert.toEntity(addForm);

        String originalFileName = file.getOriginalFilename();
        String suffix = getSuffixWithValidate(originalFileName, resourceType);

        String resourceName = PicUtil.getNameWithoutSuffix(originalFileName);
        // 做名称校验
        if (checkDuplicateName(resourceName, resourceType)) {
            throw new ServiceException("资源重复， [" + originalFileName + "]");
        }

        // 获取文件ID
        long fileId = dealResourceUpload(file, resourceType);

        // 补充实体信息
        resource.setName(resourceName);
        resource.setFileId(fileId);
        resource.setSuffix(suffix);
        resource.setCreatedBy(userId);
        resource.setUpdatedBy(userId);
        // 保存资源
        save(resource);
        return resource;
    }

    /**
     * 更新资源的缩略图信息
     *
     * @param id
     * @param thumbnailFile 缩略图base64
     */
    @Override
    public String updateThumbnail(Long id, MultipartFile thumbnailFile) {
        Resource resource = getById(id);
        if (Objects.isNull(resource)) {
            throw new ServiceException("未找到对应资源");
        }

        String errorMessage = "调用文件服务上传三维模型缩略图失败";
        MinioFileCommonVo resultData = ResultHandleUtil.handle(
                () -> minioFeignClient.addFile(GlobalConst.MODEL_RESOURCE_BUCKET, thumbnailFile),
                errorMessage);
        if (Objects.isNull(resultData)) {
            log.error(errorMessage + ", 返回数据为空");
            throw new ServiceException(errorMessage + ", 返回数据为空");
        }
        long fileId = resultData.getId();

        Resource update = new Resource();
        update.setId(resource.getId());
        update.setThumbnailBase64(fileId + "");
        updateById(update);

        return fileId + "";
    }

    /**
     * 更新三维模型的缩放比例和偏转角度
     *
     * @param form
     */
    @Override
    public void updateThreeDimensionInfo(ResourceUpdateForm form) {
        Long resourceId = form.getResourceId();
        Resource update = BeanUtil.copyProperties(form, Resource.class);
        if (Objects.nonNull(form.getAzi())) {
            update.setAzi(form.getAzi().intValue());
        }
        if (Objects.nonNull(form.getRoll())) {
            update.setRoll(form.getRoll().intValue());
        }
        if (Objects.nonNull(form.getPitch())) {
            update.setPitch(form.getPitch().intValue());
        }
        if (Objects.nonNull(form.getX())) {
            update.setX(form.getX().setScale(2, RoundingMode.HALF_UP).toPlainString());
        }
        if (Objects.nonNull(form.getY())) {
            update.setY(form.getY().setScale(2, RoundingMode.HALF_UP).toPlainString());
        }
        if (Objects.nonNull(form.getZ())) {
            update.setZ(form.getZ().setScale(2, RoundingMode.HALF_UP).toPlainString());
        }
        update.setId(resourceId);
        updateById(update);
    }

    /**
     * 判重, 同类型下不能名称不能相同
     *
     * @param name 去掉资源的后缀的名称
     * @param type
     * @return
     */
    private boolean checkDuplicateName(String name, Integer type) {
        LambdaQueryWrapper<Resource> eq = new LambdaQueryWrapper<Resource>()
                .eq(Resource::getName, name)
                .eq(Resource::getType, type)
                .eq(Resource::getIsDelete, CommonConstants.FALSE)
                .isNull(Resource::getRandomId);
        return count(eq) > 0;
    }

    private Resource checkDuplicateName(String name, Integer type, String randomId,Long businessId) {
        LambdaQueryWrapper<Resource> eq = new LambdaQueryWrapper<Resource>()
                .eq(Resource::getName, name)
                .eq(Resource::getType, type)
                .eq(Resource::getIsDelete, CommonConstants.FALSE)
                .eq(ObjectUtil.isNotNull(businessId),Resource::getBusinessId,businessId);
        if (StringUtils.isNotBlank(randomId)) {
            eq.and(a -> a.eq(Resource::getRandomId, randomId).or().isNull(Resource::getRandomId));
        } else {
            eq.isNull(Resource::getRandomId);
        }
        return getOne(eq);
    }

    /**
     * 检查是否能恢复
     * 检查当前资源的名称是否在未删除的资源中已存在
     *
     * @param name
     * @param type
     * @return
     */
    private boolean checkDuplicateNameForRecover(String name, Integer type) {
        LambdaQueryWrapper<Resource> eq = new LambdaQueryWrapper<Resource>()
                .eq(Resource::getName, name)
                .eq(Resource::getType, type)
                .eq(Resource::getIsDelete, CommonConstants.FALSE);
        return count(eq) > 0;
    }

    @Override
    public ResultPage<ResourceVo> search(ResourceSearchForm searchForm) {
        if (ResourceTypeEnum.LITERATURE.getCode().equals(searchForm.getType())) {
            searchForm.setCategory(null);
        }
        if (StrUtils.isNotBlank(searchForm.getKeyword())) {
            searchForm.setKeyword(searchForm.getKeyword().toLowerCase());
        }
        Page<Resource> resourcePage = this.baseMapper.searchByPage(searchForm.page(Resource.class), searchForm);
        ResultPage<ResourceVo> resourceVoResultPage = ResultPage.fromPage(resourcePage, ResourceVo.class);
        List<Resource> resourceList = resourcePage.getRecords();
        if (CollectionUtil.isEmpty(resourceList)) {
            return resourceVoResultPage;
        }

        Set<Long> fileIds = resourceList.parallelStream().map(Resource::getFileId).filter(Objects::nonNull).collect(Collectors.toSet());
        fileIds.addAll(resourceList.parallelStream().map(Resource::getThumbnailBase64)
                .filter(Objects::nonNull)
                .map(Long::parseLong)
                .collect(Collectors.toSet()));
        if (CollectionUtils.isEmpty(fileIds)) {
            return resourceVoResultPage;
        }

        UrlQueryRequest request = new UrlQueryRequest();
        request.setFileIds(new ArrayList<>(fileIds));
        Map<Long, String> fileIdMap = XResult.unwrap(() -> minioFeignClient.queryUrls(request), "获取文件信息失败");

        // 补充文件地址、类型、作者名称
        Map<Long, String> userInfoMap = new HashMap<>();
        List<Long> userIds = resourceList.parallelStream().map(Resource::getCreatedBy)
                .filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(userIds)) {
            userInfoMap.putAll(ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败"));
        }

        List<Long> resourceIdList = CollUtils.mapToList(resourceList, Resource::getId);
        Map<Long, List<LiteratureRelevanceVO>> literatureRelevanceMap = modelLiteratureMapService.selectMapByResourceId(resourceIdList);

        List<ResourceVo> resourceVos = resourceList.stream().map(resource -> {
            ResourceVo resourceVo = new ResourceVo();
            BeanUtils.copyProperties(resource, resourceVo);
            resourceVo.setAuthorId(resource.getCreatedBy());

            if (Objects.nonNull(resource.getAzi())) {
                resourceVo.setAzi(resource.getAzi());
            }
            if (Objects.nonNull(resource.getRoll())) {
                resourceVo.setRoll(resource.getRoll());
            }
            if (Objects.nonNull(resource.getPitch())) {
                resourceVo.setPitch(resource.getPitch());
            }
            if (Objects.nonNull(resource.getX())) {
                resourceVo.setX(new BigDecimal(resource.getX()));
            }
            if (Objects.nonNull(resource.getY())) {
                resourceVo.setY(new BigDecimal(resource.getY()));
            }
            if (Objects.nonNull(resource.getZ())) {
                resourceVo.setZ(new BigDecimal(resource.getZ()));
            }

            Long authorId = resourceVo.getAuthorId();
            resourceVo.setAuthorName(userInfoMap.get(authorId));

            // 填充资源的可用路径
            Long fileId = resourceVo.getFileId();
            if (Objects.nonNull(fileId)) {
                resourceVo.setFileUrl(fileIdMap.get(fileId));
            }
            // 三维模型的缩略图
            String thumbnailBase64 = resourceVo.getThumbnailBase64();
            if (StringUtils.isNotBlank(thumbnailBase64)) {
                try {
                    resourceVo.setThumbnailBase64(fileIdMap.get(Long.parseLong(thumbnailBase64)));
                } catch (Exception e) {
                    log.error("获取缩略图文件地址异常, fileId:{}", thumbnailBase64, e);
                }
            }

            // 处理类型
            String categoryTmp = resourceVo.getCategory();
            if (StringUtils.isNotBlank(categoryTmp)) {
                String[] strings = categoryTmp.split("\\.");
                resourceVo.setCategory(strings[strings.length - 1]);
            }

            if (literatureRelevanceMap.containsKey(resource.getId())) {
                List<LiteratureRelevanceVO> literatureRelevanceVOS = literatureRelevanceMap.get(resource.getId());
                resourceVo.setLiteratureRelevanceList(literatureRelevanceVOS);
            }

            return resourceVo;
        }).collect(Collectors.toList());
        resourceVoResultPage.setData(resourceVos);
        return resourceVoResultPage;
    }

    @Override
    public List<Model3DCategoryNodeVo> modelTree() {
        LambdaQueryWrapper<Resource> query = Wrappers.<Resource>lambdaQuery()
                .eq(Resource::getType, ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode());

        List<Resource> resources = baseMapper.selectList(query);
        Map<Long, String> fileUrlMap = getFileIdsFromResources(resources);

        Map<String, Boolean> existsCategoryMap = new HashMap<>();
        List<Model3DCategoryNodeVo> categories = new ArrayList<>();
        List<Model3DVo> models = new ArrayList<>();

        for (Resource resource : resources) {
            Model3DVo model3DVo = new Model3DVo();
            model3DVo.setName(resource.getName());
            model3DVo.setModel3dUrl(fileUrlMap.get(resource.getFileId()));
            model3DVo.setThumbnailUrl(fileUrlMap.get(Long.parseLong(resource.getThumbnailBase64())));

            String[] splits = StringUtils.split(resource.getCategory(), ".");
            if (splits.length > 0) {
                model3DVo.setCategory(splits[splits.length - 1]);

                String categoryName;
                String parentCategoryName = null;
                for (String split : splits) {
                    categoryName = split;
                    if (!existsCategoryMap.containsKey(categoryName)) {
                        Model3DCategoryNodeVo category = new Model3DCategoryNodeVo();
                        category.setName(categoryName);
                        category.setParentName(parentCategoryName);

                        categories.add(category);
                        existsCategoryMap.put(categoryName, true);
                    }
                    parentCategoryName = categoryName;
                }
            }

            models.add(model3DVo);
        }

        Map<String, List<Model3DVo>> modelGroup = models.stream().collect(Collectors.groupingBy(Model3DVo::getCategory));
        for (Model3DCategoryNodeVo category : categories) {
            category.setModels(modelGroup.get(category.getName()));
        }

        List<Model3DCategoryNodeVo> tree = TreeBuilder.build(categories);

        return tree;
    }


    public Map<Long, String> getFileIdsFromResources(List<Resource> resources) {
        Set<Long> fileIds = new HashSet<>();
        for (Resource resource : resources) {
            Long fileId = resource.getFileId();
            if (fileId != null) {
                fileIds.add(fileId);
            }
            String thumbnailBase64 = resource.getThumbnailBase64();
            if (StringUtils.isNotBlank(thumbnailBase64)) {
                fileIds.add(Long.parseLong(thumbnailBase64));
            }
        }

        if (CollectionUtil.isEmpty(fileIds)) {
            return Collections.emptyMap();
        }

        UrlQueryRequest request = new UrlQueryRequest();
        request.setFileIds(new ArrayList<>(fileIds));

        return ResultHandleUtil.handle(() -> minioFeignClient.queryUrls(request), "获取文件URL失败");
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Resource resource = getById(id);
        if (Objects.isNull(resource)) {
            throw new ServiceException("未找到对应资源");
        }
        Integer resourceType = resource.getType();
        if (ResourceTypeEnum.LITERATURE.getCode().equals(resourceType)) {
            modelLiteratureMapService.literatureRemoveCheck(resource.getId(), resource.getName());
        }

        // 逻辑删除
        Resource update = new Resource();
        update.setId(id);
        update.setIsDelete(CommonConstants.TRUE);
        updateById(update);

        // 添加回收站记录
        int type;
        if (ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode().equals(resourceType)) {
            type = RecycleEnum.TWO_DIMENSION_PIC.getCode();
        } else if (ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode().equals(resourceType)) {
            type = RecycleEnum.THREE_DIMENSION_MODEL.getCode();
        } else {
            type = RecycleEnum.LITERATURE.getCode();
        }
        RecycleAddForm form = new RecycleAddForm();
        form.setSourceId(id);
        form.setType(type);
        recycleService.add(form);
    }

    /**
     * 物理删除
     *
     * @param id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearPhysically(Long id) {
        Resource resource = getById(id);
        if (Objects.isNull(resource)) {
            return;
        }

        // 是否需要检查其他地方用到了该资源
        removeById(id);
        // 清空minio
        Long fileId = resource.getFileId();
        if (Objects.nonNull(fileId)) {
            //  minioFeignClient
            minioFeignClient.deleteBatch(fileId.toString());
        }
    }

    @Override
    public void recover(Long id) {
        Resource resource = getById(id);
        if (Objects.isNull(resource)) {
            throw new ServiceException("未找到对应资源");
        }

        // 检查是否重名
        boolean duplicate = checkDuplicateNameForRecover(resource.getName(), resource.getType());
        if (duplicate) {
            throw new ServiceException("资源名称重复，不能恢复");
        }
        checkDuplicateName(resource.getName(), resource.getType());

        Resource update = new Resource();
        update.setId(id);
        update.setIsDelete(CommonConstants.FALSE);
        updateById(update);
    }

    @Override
    @Transactional(rollbackFor = ExecutionException.class)
    public void deleteBatch(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        ids.forEach(this::delete);
    }

    @Override
    public void deleteBatchCacheResources(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        ids.forEach(this::clearPhysically);
    }

    /**
     * 清除资源库指定类型的资源，逻辑删除，非物理删除
     *
     * @param type 资源类型
     * @see ResourceTypeEnum
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clear(Integer type) {
        LambdaQueryWrapper<Resource> eq = new LambdaQueryWrapper<Resource>().eq(Resource::getType, type);
        List<Resource> list = list(eq);
        if (CollectionUtil.isNotEmpty(list)) {
            for (Resource resource : list) {
                delete(resource.getId());
            }
        }
    }

    @Override
    public void download(Long id, HttpServletResponse response) {
        Resource resource = getById(id);
        if (Objects.isNull(resource)) {
            throw new ServiceException("资源不存在");
        }
        Integer type = resource.getType();
        if (!ResourceTypeEnum.commonResources().contains(type)) {
            throw new ServiceException("非三维模型或图片资源, 禁止使用该地址下载");
        }
        try {
            Long fileId = resource.getFileId();

            MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
            fileInfoGetRequest.setIds(Collections.singletonList(fileId));

            JsonNode resultJsonNode = ResultHandleUtil.handle(() -> minioFeignClient.infos(fileInfoGetRequest), "获取文件信息失败");
            ArrayNode array = (ArrayNode) resultJsonNode;
            if (array.isEmpty()) {
                throw new ServiceException("获取文件异常");
            }
            String originalName = array.get(0).get("originalName").asText();
            CommonUtil.setHeaderFileName(response, originalName);
            InputStream inputStream = minioFeignClient.downloadFile(fileId);
            IOUtils.copy(inputStream, response.getOutputStream());
            response.getOutputStream().flush();
        } catch (IOException e) {
            throw new ServiceException("获取文件异常");
        }
    }

    @Override
    public void getLiterature(Long id, HttpServletResponse response) {
        Resource resource = getById(id);
        if (Objects.isNull(resource)) {
            throw new ServiceException("资源不存在");
        }
        Integer type = resource.getType();
        if (!ResourceTypeEnum.encryptResources().contains(type)) {
            throw new ServiceException("非文献资源, 禁止使用该地址下载");
        }
        try {
            Long fileId = resource.getFileId();
            MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
            fileInfoGetRequest.setIds(Collections.singletonList(fileId));

            JsonNode resultJsonNode = ResultHandleUtil.handle(() -> minioFeignClient.infos(fileInfoGetRequest), "获取文件信息失败");
            ArrayNode array = (ArrayNode) resultJsonNode;
            if (array.isEmpty()) {
                throw new ServiceException("获取文件异常");
            }
            String originalName = array.get(0).get("originalName").asText();
            CommonUtil.setHeaderFileName(response, originalName);
            InputStream inputStream = minioFeignClient.downloadFile(fileId);
            inputStream = EncryptUtil.decryptInputStreamWithAes(inputStream);
            IOUtils.copy(inputStream, response.getOutputStream());
            response.getOutputStream().flush();
        } catch (IOException e) {
            throw new ServiceException("获取文件异常");
        }
    }

    @Override
    public Map<Long, String> selectMapByIdList(List<Long> resourceIdList) {
        if (CollUtils.isEmpty(resourceIdList)) {
            return Collections.emptyMap();
        }
        List<Resource> resources = listByIds(resourceIdList);
        return CollUtils.listToMap(resources, Resource::getId, Resource::getName);
    }

    @Override
    public void updateLiterature(LiteratureUpdateRequest request) {
        Resource resource = BeanUtil.toBean(request, Resource.class);

        if (request.getCoverFile() != null) {
            MinioFileCommonVo uploadedCoverFile = xMinioClient.upload(Constants.LITERATURE_COVER_BUCKET, request.getCoverFile());
            resource.setCoverUrl(uploadedCoverFile.getFullPath());
        }

        updateById(resource);
    }
}
