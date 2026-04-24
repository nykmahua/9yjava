package com.vire.code.behavior.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.MinioConfig;
import com.vire.code.base.utils.ParallelUtil;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.behavior.constant.BehaviorCategoryConstant;
import com.vire.code.behavior.constant.VireConstant;
import com.vire.code.behavior.entity.dto.BehaviorCategoryDTO;
import com.vire.code.behavior.entity.dto.ComponentInfo;
import com.vire.code.behavior.entity.dto.ParaModuleInfo;
import com.vire.code.behavior.entity.form.*;
import com.vire.code.behavior.entity.model.BehaviorCategory;
import com.vire.code.behavior.entity.model.model.MAtomicActionDo;
import com.vire.code.behavior.entity.model.model.MAtomicActionSchemeDo;
import com.vire.code.behavior.entity.vo.BehaviorCategoryVo;
import com.vire.code.behavior.entity.vo.BehaviorTree;
import com.vire.code.behavior.entity.vo.model.MAtomicActionParseVo;
import com.vire.code.behavior.entity.vo.model.MAtomicActionVo;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.enums.BehaviorCategoryNodeTypeEnum;
import com.vire.code.behavior.enums.BehaviorTypeEnum;
import com.vire.code.behavior.mapper.BehaviorCategoryMapper;
import com.vire.code.behavior.service.master.MAtomicActionSchemeService;
import com.vire.code.behavior.service.master.MAtomicActionService;
import com.vire.code.behavior.utils.*;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/13 9:46
 */
@Slf4j
@Service(value = "behaviorCategoryServiceV1")
public class BehaviorCategoryService extends ServiceImpl<BehaviorCategoryMapper, BehaviorCategory> {

    @Autowired
    private MAtomicActionSchemeService mAtomicActionSchemeService;

    @Autowired
    private MAtomicActionService mAtomicActionService;
    @Autowired
    private NativeDllLoadUtil dllLoadUtil;

    @Autowired
    private MinioUtils minioUtils;
    @Autowired
    private MinioConfig minioConfig;
    //    @Autowired
//    private MinioClient minioClient;
    @Autowired
    private MinioFeignClient minioFeignClient;

    public List<BehaviorCategoryVo> tree(BehaviorCategoryQueryForm queryForm) {
        String keyword = queryForm.getKeyword();
        LambdaQueryWrapper<BehaviorCategory> queryWrapper = new LambdaQueryWrapper<BehaviorCategory>()
                .select(BehaviorCategory::getAbsolutePath)
                .eq(BehaviorCategory::getIsDeleted, CommonConstants.FALSE)
                .eq(BehaviorCategory::getType, queryForm.getType());
        if (StringUtils.isNotBlank(keyword)) {
            queryWrapper.and(q -> q.like(BehaviorCategory::getName, keyword.trim()).or().like(BehaviorCategory::getTags,keyword.trim()));
        }
        List<Long> allIds = list(queryWrapper).stream().flatMap(a -> Arrays.stream(a.getAbsolutePath().split("\\."))).map(Long::parseLong).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(allIds)) {
            return Collections.emptyList();
        }
        // 所有的分类节点
        List<BehaviorCategory> commonCategories = listByIds(allIds);
        // 过滤出目标节点
        List<BehaviorCategory> targetNodes = commonCategories.stream().filter(a -> BehaviorCategoryNodeTypeEnum.DATA.name().equals(a.getNodeType())).collect(Collectors.toList());
        Map<Long, MAtomicActionDo> minioFileUrlMap = new HashMap<>();
        if (BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name().equals(queryForm.getType()) && CollectionUtil.isNotEmpty(targetNodes)) {
            List<Long> ids = targetNodes.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
            minioFileUrlMap.putAll(mAtomicActionService.listByIds(ids).stream().collect(Collectors.toMap(MAtomicActionDo::getId, a -> a)));
        }
        Map<Long, MAtomicActionDo> conditionMap = new HashMap<>();
        if (BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name().equals(queryForm.getType()) && CollectionUtil.isNotEmpty(targetNodes)) {
            List<Long> ids = targetNodes.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
            conditionMap.putAll(mAtomicActionService.listByIds(ids).stream().collect(Collectors.toMap(MAtomicActionDo::getId, a -> a)));
        }
        Map<Long, MAtomicActionSchemeDo> behaviorMap = new HashMap<>();
        if (BehaviorCategoryDataTypeEnum.BEHAVIOR.name().equals(queryForm.getType()) && CollectionUtil.isNotEmpty(targetNodes)) {
            List<Long> ids = targetNodes.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
            behaviorMap.putAll(mAtomicActionSchemeService.listByIds(ids).stream().collect(Collectors.toMap(MAtomicActionSchemeDo::getId, a -> a)));
        }

        Map<Long, MAtomicActionDo> activityDiagramNodeMap = new HashMap<>();
        if (BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_NODE.name().equals(queryForm.getType()) && CollectionUtil.isNotEmpty(targetNodes)) {
            List<Long> ids = targetNodes.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
            activityDiagramNodeMap.putAll(mAtomicActionService.listByIds(ids).stream().collect(Collectors.toMap(MAtomicActionDo::getId, a -> a)));
        }
        Map<Long, MAtomicActionDo> activityDiagramConditionMap = new HashMap<>();
        if (BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_CONDITION.name().equals(queryForm.getType()) && CollectionUtil.isNotEmpty(targetNodes)) {
            List<Long> ids = targetNodes.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
            activityDiagramConditionMap.putAll(mAtomicActionService.listByIds(ids).stream().collect(Collectors.toMap(MAtomicActionDo::getId, a -> a)));
        }

        Map<Long, MAtomicActionDo> stateMachineMap = new HashMap<>();
        if (BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name().equals(queryForm.getType()) && CollectionUtil.isNotEmpty(targetNodes)) {
            List<Long> ids = targetNodes.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
            stateMachineMap.putAll(mAtomicActionService.listByIds(ids).stream().collect(Collectors.toMap(MAtomicActionDo::getId, a -> a)));
        }
        Map<Long, MAtomicActionDo> stateMachineConditionMap = new HashMap<>();
        if (BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name().equals(queryForm.getType()) && CollectionUtil.isNotEmpty(targetNodes)) {
            List<Long> ids = targetNodes.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
            stateMachineConditionMap.putAll(mAtomicActionService.listByIds(ids).stream().collect(Collectors.toMap(MAtomicActionDo::getId, a -> a)));
        }

        List<String> queryTags = queryForm.getTags();
        boolean filterTags = queryTags != null && !queryTags.isEmpty();

        // 转换VO
        Stream<BehaviorCategoryVo> dataStream = commonCategories.stream().map(a -> {
            BehaviorCategoryVo behaviorCategoryVo = BeanUtil.copyProperties(a, BehaviorCategoryVo.class);
            if (BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name().equals(queryForm.getType())) {
                MAtomicActionDo mAtomicActionDo = minioFileUrlMap.get(behaviorCategoryVo.getId());
                if (Objects.nonNull(mAtomicActionDo)) {
                    behaviorCategoryVo.setAtomicActionNodeType(mAtomicActionDo.getNodeType());
                    behaviorCategoryVo.setMinioPath(mAtomicActionDo.getMinioPath());
                    behaviorCategoryVo.setFileName(mAtomicActionDo.getFileName());
                    behaviorCategoryVo.setJson(mAtomicActionDo.getJson());
                }
            }
            if (BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name().equals(queryForm.getType())) {
                MAtomicActionDo mAtomicActionDo = conditionMap.get(behaviorCategoryVo.getId());
                if (Objects.nonNull(mAtomicActionDo)) {
                    behaviorCategoryVo.setAtomicActionNodeType(mAtomicActionDo.getNodeType());
                    behaviorCategoryVo.setMinioPath(mAtomicActionDo.getMinioPath());
                    behaviorCategoryVo.setFileName(mAtomicActionDo.getFileName());
                    behaviorCategoryVo.setJson(mAtomicActionDo.getJson());
                }
            }
            if (BehaviorCategoryDataTypeEnum.BEHAVIOR.name().equals(queryForm.getType())) {
                MAtomicActionSchemeDo mAtomicActionSchemeDo = behaviorMap.get(behaviorCategoryVo.getId());
                if (Objects.nonNull(mAtomicActionSchemeDo)) {
                    behaviorCategoryVo.setMinioPath(mAtomicActionSchemeDo.getFileUrl());
                    behaviorCategoryVo.setFileUrl(mAtomicActionSchemeDo.getFileUrl());
                    behaviorCategoryVo.setSchemeJson(mAtomicActionSchemeDo.getSchemeJson());
                    behaviorCategoryVo.setActionJson(mAtomicActionSchemeDo.getActionJson());
                    behaviorCategoryVo.setZipPath(mAtomicActionSchemeDo.getZipUrl());
                    Integer schemeType = mAtomicActionSchemeDo.getSchemeType();
                    if (schemeType == null) {
                        schemeType = VireConstant.SCHEME_TYPE_BEHAVIOR_TREE;
                    }
                    behaviorCategoryVo.setSchemeType(schemeType);
                }
            }

            if (BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_NODE.name().equals(queryForm.getType())) {
                MAtomicActionDo mAtomicActionDo = activityDiagramNodeMap.get(behaviorCategoryVo.getId());
                if (Objects.nonNull(mAtomicActionDo)) {
                    behaviorCategoryVo.setAtomicActionNodeType(mAtomicActionDo.getNodeType());
                    behaviorCategoryVo.setName(mAtomicActionDo.getActionName());
                    behaviorCategoryVo.setMinioPath(mAtomicActionDo.getMinioPath());
                    behaviorCategoryVo.setFileName(mAtomicActionDo.getFileName());
                    behaviorCategoryVo.setJson(mAtomicActionDo.getJson());
                }
            }
            if (BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_CONDITION.name().equals(queryForm.getType())) {
                MAtomicActionDo mAtomicActionDo = activityDiagramConditionMap.get(behaviorCategoryVo.getId());
                if (Objects.nonNull(mAtomicActionDo)) {
                    behaviorCategoryVo.setAtomicActionNodeType(mAtomicActionDo.getNodeType());
                    behaviorCategoryVo.setName(mAtomicActionDo.getActionName());
                    behaviorCategoryVo.setMinioPath(mAtomicActionDo.getMinioPath());
                    behaviorCategoryVo.setFileName(mAtomicActionDo.getFileName());
                    behaviorCategoryVo.setJson(mAtomicActionDo.getJson());
                }
            }

            if (BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name().equals(queryForm.getType())) {
                MAtomicActionDo mAtomicActionDo = stateMachineMap.get(behaviorCategoryVo.getId());
                if (Objects.nonNull(mAtomicActionDo)) {
                    behaviorCategoryVo.setAtomicActionNodeType(mAtomicActionDo.getNodeType());
                    behaviorCategoryVo.setName(mAtomicActionDo.getActionName());
                    behaviorCategoryVo.setMinioPath(mAtomicActionDo.getMinioPath());
                    behaviorCategoryVo.setFileName(mAtomicActionDo.getFileName());
                    behaviorCategoryVo.setJson(mAtomicActionDo.getJson());
                }
            }
            if (BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name().equals(queryForm.getType())) {
                MAtomicActionDo mAtomicActionDo = stateMachineConditionMap.get(behaviorCategoryVo.getId());
                if (Objects.nonNull(mAtomicActionDo)) {
                    behaviorCategoryVo.setAtomicActionNodeType(mAtomicActionDo.getNodeType());
                    behaviorCategoryVo.setName(mAtomicActionDo.getActionName());
                    behaviorCategoryVo.setMinioPath(mAtomicActionDo.getMinioPath());
                    behaviorCategoryVo.setFileName(mAtomicActionDo.getFileName());
                    behaviorCategoryVo.setJson(mAtomicActionDo.getJson());
                }
            }

            List<String> aTags = a.getTags();

            if (filterTags && aTags != null && !aTags.isEmpty()) {
                if (new HashSet<>(aTags).containsAll(queryTags)) {
                    behaviorCategoryVo.setRecommend(true);
                }
            }

            return behaviorCategoryVo;
        });

        if (filterTags) {
            dataStream = dataStream.sorted((o1, o2) -> {
                boolean o1Matched = false;
                boolean o2Matched = false;

                List<String> o1Tags = o1.getTags();
                List<String> o2Tags = o2.getTags();

                if (o1Tags != null && !o1Tags.isEmpty()) {
                    if (new HashSet<>(o1Tags).containsAll(queryTags)) {
                        o1Matched = true;
                    }
                }

                if (o2Tags != null && !o2Tags.isEmpty()) {
                    if (new HashSet<>(o2Tags).containsAll(queryTags)) {
                        o2Matched = true;
                    }
                }

                if (o1Matched && !o2Matched) {
                    return -1;
                } else if (!o1Matched && o2Matched) {
                    return 1;
                }
                return 0;
            });
        }
        List<BehaviorCategoryVo> data = dataStream.collect(Collectors.toList());

        return constructTree(data);
    }

    public List<BehaviorCategoryVo> constructTree(List<BehaviorCategoryVo> dataList) {
        List<BehaviorCategoryVo> rootList = dataList.stream().filter(a -> Objects.equals(a.getParentId(), 0L)).collect(Collectors.toList());

        Map<Long, List<BehaviorCategoryVo>> parentIdMap = dataList.stream().collect(Collectors.groupingBy(BehaviorCategoryVo::getParentId));

        List<BehaviorCategoryVo> tmpList = rootList;
        while (CollectionUtil.isNotEmpty(tmpList)) {
            List<BehaviorCategoryVo> nextIteList = new ArrayList<>();
            for (BehaviorCategoryVo currentCategory : tmpList) {
                Long id = currentCategory.getId();
                List<BehaviorCategoryVo> children = parentIdMap.get(id);
                if (CollectionUtil.isNotEmpty(children)) {
                    nextIteList.addAll(children);
                    currentCategory.setChildren(children);
                }
            }
            tmpList = nextIteList;
        }
        return rootList;
    }

    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public BehaviorCategory addCategory(BehaviorCategoryAddForm addForm) {
        Long parentId = addForm.getParentId();
        // 校验父类型是否存在
        BehaviorCategory parentBehaviorCategory = validateParentExist(parentId);
        // 校验名称是否重复
        BehaviorCategory category = validateNameExist(addForm.getType(), parentId, addForm.getName(), addForm.getNodeType());
        if (ObjectUtil.isNotNull(category)) {
            return category;
        }
        BehaviorCategory behaviorCategory = BeanUtil.toBean(addForm, BehaviorCategory.class);
        behaviorCategory.setAbsolutePath("");
        save(behaviorCategory);
        // 设置 absolutePath
        String absolutePath = Objects.isNull(parentBehaviorCategory) ? behaviorCategory.getId().toString() : String.join(".", parentBehaviorCategory.getAbsolutePath(), behaviorCategory.getId().toString());
        behaviorCategory.setAbsolutePath(absolutePath);
        updateById(behaviorCategory);

        MAtomicActionVo mAtomicActionVo = BeanUtil.copyProperties(addForm, MAtomicActionVo.class);
        mAtomicActionVo.setId(behaviorCategory.getId());
        // 对原子行为节点/原子条件节点做兼容处理
        if ((BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name().equals(addForm.getType()) || BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name().equals(addForm.getType()))
                && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
            mAtomicActionService.addOrUpdate(mAtomicActionVo);
        }

        if (BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name().equals(addForm.getType()) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
            mAtomicActionUpdate(mAtomicActionVo, BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());
        } else if (BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name().equals(addForm.getType()) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
            mAtomicActionUpdate(mAtomicActionVo, BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        } else if (BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_NODE.name().equals(addForm.getType())) {
            mAtomicActionUpdate(mAtomicActionVo, BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_NODE.name());
        } else if (BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_CONDITION.name().equals(addForm.getType())) {
            mAtomicActionUpdate(mAtomicActionVo, BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_CONDITION.name());
        }

        // 保存行为
        if (BehaviorCategoryDataTypeEnum.BEHAVIOR.name().equals(addForm.getType()) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
            addMAtomicActionScheme(addForm, behaviorCategory.getId());
        }
        return behaviorCategory;
    }


    @SneakyThrows
    public void mAtomicActionUpdate(MAtomicActionVo mAtomicActionVo, String type) {
        MAtomicActionDo mAtomicActionDo = BeanUtil.copyProperties(mAtomicActionVo, MAtomicActionDo.class);
        MultipartFile file = mAtomicActionVo.getFile();
        String dir = LocalCacheUtil.actionLocalCachePath();

        if (null != file) {
            String originalFilename = file.getOriginalFilename();
            File newFile = FileUtil.newFile(dir + File.separator + originalFilename);
            File touch = FileUtil.touch(newFile);
//            try {
//                file.transferTo(touch);
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
            String state = null;
            if (type.equals(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name())) {
                state = dllLoadUtil.parserStateMachineNode(touch.getAbsolutePath());
            } else if (type.equals(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name())) {
                state = dllLoadUtil.parserStateMachineConditionNode(touch.getAbsolutePath());
            } else if (type.equals(BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_NODE.name()) || type.equals(BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_CONDITION.name())) {
                state = dllLoadUtil.parserActivityNode(touch.getAbsolutePath());
            }
            mAtomicActionDo.setJson(state);
            mAtomicActionDo.setActionName(originalFilename.split("\\.")[0]);
            // 上传minio
            String url = minioUtils.uploadFile(FileUtils.fileToMultipartFile(touch), minioConfig.getBucketNameModel(), FileUtils.randomFileNameByDate());
            mAtomicActionDo.setMinioPath(minioUtils.setModelBucketPath(url));
        }

        MAtomicActionDo byId = mAtomicActionService.getById(mAtomicActionVo.getId());

        if (Objects.isNull(byId)) {
            mAtomicActionService.save(mAtomicActionDo);
        } else {
            mAtomicActionService.updateById(mAtomicActionDo);
        }
    }

    private void addMAtomicActionScheme(BehaviorCategoryAddForm addForm, Long id) {
        MAtomicActionSchemeDo mAtomicActionScheme = new MAtomicActionSchemeDo();
        if (StringUtils.isBlank(addForm.getActionJson())) {
            JSONObject actionJson = new JSONObject();
            actionJson.put("processorName", addForm.getName());
            actionJson.put("processorType", "WSF_SCRIPT_PROCESSOR");
            addForm.setActionJson(actionJson.toJSONString());
        }
        mAtomicActionScheme.setActionJson(addForm.getActionJson());
        mAtomicActionScheme.setSchemeJson(addForm.getSchemaJson());
        mAtomicActionScheme.setDesc(addForm.getDesc());
        mAtomicActionScheme.setType("4");
        Integer schemeType = addForm.getSchemeType();
        if (schemeType == null) {
            schemeType = VireConstant.SCHEME_TYPE_BEHAVIOR_TREE;
        }
        mAtomicActionScheme.setSchemeType(schemeType);
        mAtomicActionScheme.setName(addForm.getName());
        mAtomicActionScheme.setId(id);
        if (StringUtils.isBlank(mAtomicActionScheme.getName())) throw new ServiceException("名称不能为空");
        if (!StringUtils.isBlank(addForm.getZipPath())) {
            mAtomicActionScheme.setZipUrl(addForm.getZipPath());
        }
        if (addForm.getFileId() != null) {
            mAtomicActionScheme.setFileId(addForm.getFileId());
        }
        mAtomicActionSchemeService.saveOrUpdate(mAtomicActionScheme);

        // 兼容actionJson传值
        if (StringUtils.isNotBlank(addForm.getActionJson())) {
            MAtomicActionParseVo parseVo = new MAtomicActionParseVo();
            parseVo.setSchemeId(mAtomicActionScheme.getId());
            parseVo.setActionJson(addForm.getActionJson());
            parseVo.setSchemeJson(addForm.getSchemaJson());
            parseVo.setName(addForm.getName());
            parseVo.setType(String.valueOf(schemeType));
            mAtomicActionService.parseLastJson(parseVo);
        }
    }

    /**
     * 编辑分类
     *
     * @param editForm
     */
    public void editCategory(BehaviorCategoryEditForm editForm) {
        // TODO
        BehaviorCategory behaviorCategory = new BehaviorCategory();
        behaviorCategory.setId(editForm.getId());
        behaviorCategory.setName(editForm.getName());
        behaviorCategory.setDesc(editForm.getDesc());
        behaviorCategory.setTags(editForm.getTags());
        updateById(behaviorCategory);
    }

    /**
     * 删除指定分类
     *
     * @param id 分类ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delCategory(Long id) {
        BehaviorCategory behaviorCategory = getById(id);
        if (Objects.isNull(behaviorCategory)) {
            return;
        }

        // where absolutePath = #{absolutePath} or absolutePath like '#{absolutePath}.%'
        String absolutePath = behaviorCategory.getAbsolutePath();
        LambdaQueryWrapper<BehaviorCategory> queryWrapper = new LambdaQueryWrapper<BehaviorCategory>()
                .and(a -> a.eq(BehaviorCategory::getAbsolutePath, absolutePath).or().likeRight(BehaviorCategory::getAbsolutePath, absolutePath + "."));

        List<Long> includeIds = list(queryWrapper).stream().map(BehaviorCategory::getId).collect(Collectors.toList());
        // 清除自身和下级
        BehaviorCategory update = new BehaviorCategory();
        update.setIsDeleted(CommonConstants.TRUE);
        remove(queryWrapper);

        if (BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name().equals(behaviorCategory.getType()) || BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name().equals(behaviorCategory.getType())) {
            if (CollectionUtil.isNotEmpty(includeIds)) {
                mAtomicActionService.removeByIds(includeIds);
            }
        }

        if (BehaviorCategoryDataTypeEnum.BEHAVIOR.name().equals(behaviorCategory.getType())) {
            if (CollectionUtil.isNotEmpty(includeIds)) {
                mAtomicActionSchemeService.removeByIds(includeIds);
            }
        }
    }

    /**
     * 上传行为树
     *
     * @param behaviorParentId 行为父 ID
     * @param file             上传文件
     */
    @Transactional(rollbackFor = Exception.class)
    public void uploadBehaviorTree(Long behaviorParentId, String label, MultipartFile file) {
        String rootPath = null;
        String jsonFilePath = null;
        try {
            // 1.解压至本地目录
            rootPath = unzipAndGetRootPath(file);
            // 2.校验文件
            String processorDir = checkBehaviorDir(rootPath);
            // 3.调用dll获取到多个行为树，及其树形结构
            jsonFilePath = ModelLibraryImportUtil.getModelLibraryJsonFile(processorDir);
            // 4.转为对象
            List<BehaviorTree> behaviorTrees = getBehaviorTrees(processorDir, jsonFilePath);
            // 5.上传minio
            Result<MinioFileCommonVo> minioFileCommonVoResult = minioFeignClient.addFile(minioConfig.getBucketNameModel(), file);
            String zipPath = minioUtils.setModelBucketPath(minioFileCommonVoResult.getData().getMinioPath());
            Long minioFileId = minioFileCommonVoResult.getData().getId();
            if (CollUtil.isEmpty(behaviorTrees)) {
                return;
            }
            // 3、循环处理行为树
            for (BehaviorTree behaviorTree : behaviorTrees) {
                dealBehavior(behaviorParentId, processorDir, label, behaviorTree, null, false, zipPath, minioFileId);
            }
        } finally {
            FileUtil.del(rootPath);
            if (Objects.nonNull(jsonFilePath)) {
                FileUtil.del(jsonFilePath);
            }
        }
    }

    private String unzipAndGetRootPath(MultipartFile file) {
        String randomDir = LocalCacheUtil.obtainRandomActionLocalCachePath();
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            ZipUtil.unzip(inputStream, new File(randomDir), StandardCharsets.UTF_8);
        } catch (IOException ioException) {
            throw new ServiceException("未获取到上传的文件数据");
        }
        return randomDir;
    }

    @Transactional(rollbackFor = Exception.class)
    public void editBehaviorTreeAndName(BehaviorTreeScriptEditNameForm form) {
        // 修改分类表
        BehaviorCategory behaviorCategory = BeanUtil.toBean(form, BehaviorCategory.class);
        updateById(behaviorCategory);

        // 修改方案表
        MAtomicActionSchemeDo mAtomicActionSchemeDo = mAtomicActionSchemeService.update(form.getId(), form.getName());

        MAtomicActionParseVo parseVo = BeanUtil.toBean(mAtomicActionSchemeDo, MAtomicActionParseVo.class);
        parseVo.setSchemeId(mAtomicActionSchemeDo.getId());
        parseVo.setType(String.valueOf(mAtomicActionSchemeDo.getSchemeType()));
        mAtomicActionService.parseLastJson(parseVo);
    }


    @Transactional(rollbackFor = Exception.class)
    public void modifyTags(BehaviorCategoryTagModifyRequest request) {
        BehaviorCategory originCategory = getById(request.getId());
        if (originCategory == null) {
            throw new ServiceException("分类不存在");
        }
        BehaviorCategory updatedCategory = new BehaviorCategory();
        updatedCategory.setId(request.getId());
        updatedCategory.setTags(request.getTags());
        baseMapper.updateById(updatedCategory);
    }


    public static final String uuidRegex = "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}";

    @Transactional(rollbackFor = Exception.class)
    public void editBehaviorTreeName(BehaviorTreeScriptEditName form) {
        BehaviorCategory originCategory = validateExist(form.getId(), "分类不存在");
        mAtomicActionSchemeService.validateExist(form.getId());

        String script = form.getScript();
        script = script.replaceAll("_" + uuidRegex, "");
        form.setScript(script);

        String randomDir = LocalCacheUtil.obtainRandomActionLocalCachePath();

        String jsonFilePath = null;
        try {
            org.apache.commons.io.FileUtils.writeByteArrayToFile(new File(Paths.get(randomDir, "dir").toAbsolutePath().toString(), "setup.txt"), form.getScript().getBytes());
            String processorDir = checkBehaviorDir(randomDir);


            // 2、调用dll获取到多个行为树，及其树形结构
            jsonFilePath = ModelLibraryImportUtil.getModelLibraryJsonFileName(processorDir);
            List<BehaviorTree> behaviorTrees = getBehaviorTrees(processorDir, jsonFilePath);
            //只能修改行为树的名称其他名称修改需要加字段，目前只提供一个名称

            // 3、处理多个行为树
            if (CollectionUtil.isNotEmpty(behaviorTrees)) {
                behaviorTrees.get(0).setBehaviorTreeName(form.getName());
                for (BehaviorTree behaviorTree : behaviorTrees) {
                    dealBehavior(originCategory.getParentId(), processorDir, originCategory.getLabel(), behaviorTree, form.getId(), true, null, null);
                }
            }
        } catch (IOException e) {
            throw new ServiceException("未获取到上传的文件数据");
        } finally {
            try {
                FileUtil.del(randomDir);
                if (Objects.nonNull(jsonFilePath)) {
                    FileUtil.del(jsonFilePath);
                }
            } catch (Exception ignore) {

            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void editBehaviorTree(BehaviorTreeScriptEditForm form) {
        BehaviorCategory originCategory = getById(form.getId());
        if (originCategory == null) {
            throw new ServiceException("分类不存在");
        }

        MAtomicActionSchemeDo originScheme = mAtomicActionSchemeService.getById(form.getId());
        if (originScheme == null) {
            throw new ServiceException("行为树不存在");
        }

        String script = form.getScript();
        script = script.replaceAll("_" + uuidRegex, "");
        form.setScript(script);

        String randomDir = LocalCacheUtil.obtainRandomActionLocalCachePath();
        String jsonFilePath = null;
        try {
            org.apache.commons.io.FileUtils.writeByteArrayToFile(new File(Paths.get(randomDir, "dir").toAbsolutePath().toString(), "setup.txt"), form.getScript().getBytes());
            String processorDir = checkBehaviorDir(randomDir);

            // 2、调用dll获取到多个行为树，及其树形结构
            jsonFilePath = ModelLibraryImportUtil.getModelLibraryJsonFile(processorDir);
            List<BehaviorTree> behaviorTrees = getBehaviorTrees(processorDir, jsonFilePath);

            // 3、处理多个行为树
            if (CollectionUtil.isNotEmpty(behaviorTrees)) {
                for (BehaviorTree behaviorTree : behaviorTrees) {
                    dealBehavior(originCategory.getParentId(), processorDir, originCategory.getLabel(), behaviorTree, form.getId(), true, null, null);
                }
            }
        } catch (IOException e) {
            throw new ServiceException("未获取到上传的文件数据");
        } finally {
            try {
                FileUtil.del(randomDir);
                if (Objects.nonNull(jsonFilePath)) {
                    FileUtil.del(jsonFilePath);
                }
            } catch (Exception ignore) {

            }
        }
    }

    public List<BehaviorTree> getBehaviorTrees(String processorDir, String jsonFilePath) {
        try {
            List<BehaviorTree> behaviorTrees = new ArrayList<>();
            Consumer<ComponentInfo> componentInfoConsumer = consumerComponentInfoWhenUpload(processorDir, behaviorTrees);
            Map<String, String> behaviorNodeMap = new HashMap<>();
            ModelLibraryAnalyseUtil.getModels(jsonFilePath, componentInfoConsumer, behaviorNode -> {
                String name = behaviorNode.get("name").asText();
                behaviorNodeMap.put(name, behaviorNode.toString());
            });
            for (BehaviorTree behaviorTree : behaviorTrees) {
                List<BehaviorTree.BehaviorNode> behaviorNodes = constructTree(JSON.parseObject(behaviorTree.getBehaviorTree().toString()), behaviorNodeMap);
                behaviorTree.setBehaviorTreeNode(behaviorNodes);
            }
            return behaviorTrees;
        } catch (Exception e) {
            log.error("处理模型库异常", e);
            throw new ServiceException("处理模型库异常, " + e.getMessage());
        }
    }

    public Consumer<ComponentInfo> consumerComponentInfoWhenUpload(String processorDir, List<BehaviorTree> behaviorTrees) {
        return model -> {
            ParaModuleInfo modelParaModuleInfo = model.getParaModule();
            // 保存行为树映射
            JsonNode behaviorTreeJson = model.getBehaviorTree();
            if (Objects.nonNull(behaviorTreeJson)) {
                String behaviorTreeName = modelParaModuleInfo.getModule();
                String behaviorTreeType = modelParaModuleInfo.getParentType();
                String sourceFile = modelParaModuleInfo.getSourceFile();
                // 通过sourceFile获取到实际的行为树名称
                // TODO 通过dllUtil获取到实际的behaviorTree的name属性名称
                BehaviorTree behaviorTree = new BehaviorTree();
                behaviorTree.setBehaviorTreeName(behaviorTreeName);
                behaviorTree.setBehaviorTreeType(behaviorTreeType);
                behaviorTree.setBehaviorTree(behaviorTreeJson);
                behaviorTree.setSourceFile(sourceFile);
                behaviorTrees.add(behaviorTree);
            }
        };
    }

    private List<BehaviorTree.BehaviorNode> constructTree(JSONObject behaviorTree, Map<String, String> behaviorNodeMap) {
        behaviorTree.put("parentId", "");
        behaviorTree.put("id", "0");

        List<JSONObject> tmpList = new ArrayList<>();
        tmpList.add(behaviorTree);
        List<BehaviorTree.BehaviorNode> trees = new ArrayList<>();
        while (CollectionUtil.isNotEmpty(tmpList)) {
            List<JSONObject> targetList = new ArrayList<>();
            for (JSONObject tmp : tmpList) {
                String type = tmp.getString("type");
                if (com.vire.code.utils.StringUtils.isBlank(type)) {
                    continue;
                }

                BehaviorTree.BehaviorNode behaviorNode = new BehaviorTree.BehaviorNode();
                behaviorNode.setName(tmp.getString("name"));
                behaviorNode.setType(tmp.getString("type"));
                behaviorNode.setId(tmp.getString("id"));
                behaviorNode.setParentId(tmp.getString("parentId"));

                if ("behavior_node".equals(type)) {
                    String behaviorNodeDetail = behaviorNodeMap.get(tmp.getString("name"));
                    if (StringUtils.isNotBlank(behaviorNodeDetail)) {
                        if (com.vire.code.utils.StringUtils.isNotBlank(behaviorNodeDetail)) {
                            behaviorNode.setScriptVariable(JSON.parseObject(behaviorNodeDetail).getJSONArray("scriptVariables").toJavaList(BehaviorTree.Param.class));
                            behaviorNode.setSourceFile(JSON.parseObject(behaviorNodeDetail).getString("sourceFile"));
                        }
                    }
                }
                trees.add(behaviorNode);

                JSONArray children = tmp.getJSONArray("children");
                if (Objects.nonNull(children) && !children.isEmpty()) {
                    for (int i = 0; i < children.size(); i++) {
                        JSONObject child = children.getJSONObject(i);
                        child.put("parentId", tmp.getString("id"));
                        child.put("id", tmp.getString("id") + "-" + i);
                        targetList.add(child);
                    }
                }
            }
            tmpList = targetList;
        }
        return trees;
    }


    /**
     * 保存单个行为树
     *
     * @param behaviorParentId
     * @param processorDir
     * @param behaviorTree
     */
    @Transactional(rollbackFor = Exception.class)
    public void dealBehavior(Long behaviorParentId, String processorDir, String label, BehaviorTree behaviorTree, Long id, boolean editMode, String zipPath, Long minioFileId) {
        String behaviorTreeName = behaviorTree.getBehaviorTreeName();
        String behaviorTreeType = behaviorTree.getBehaviorTreeType();
        List<BehaviorTree.BehaviorNode> behaviorTreeNodes = behaviorTree.getBehaviorTreeNode();
        String sourceFile = behaviorTree.getSourceFile();

        // 非编辑模式
        if (!editMode) {
            Integer i = this.baseMapper.selectCount(
                    new LambdaQueryWrapper<BehaviorCategory>()
                            .eq(BehaviorCategory::getParentId, behaviorParentId)
                            .eq(BehaviorCategory::getName, behaviorTreeName)
                            .eq(BehaviorCategory::getIsDeleted, CommonConstants.FALSE));
            // 该行为树存在 ，不再处理该行为树
            if (i > 0) {
                return;
            }
        }


        // 获取节点树内容
        File processFile = Paths.get(processorDir, sourceFile).toFile();
        String processParseContent = dllLoadUtil.getProcessorVar(processFile.toString());
        log.info("获取到的json信息, {}", processParseContent);
        JSONObject processParseObject;
        try {
            processParseObject = JSON.parseObject(processParseContent);
        } catch (Exception e) {
            log.error("解析行为树内容异常", e);
            throw new ServiceException("解析行为树内容异常");
        }
        String rawContent = processParseObject.getString("script");
        JSON variableList = processParseObject.getJSONArray("varList");

        behaviorTreeNodes = Objects.isNull(behaviorTreeNodes) ? new ArrayList<>() : behaviorTreeNodes;
        // 找出原子行为节点
        List<String> behaviorNodeIncludeNameList = behaviorTreeNodes.stream()
                .filter(a -> "behavior_node".equals(a.getType()) && StringUtils.isNotBlank(a.getSourceFile()))
                .map(BehaviorTree.BehaviorNode::getSourceFile)
                .distinct()
                .collect(Collectors.toList());
        Map<String, MAtomicActionDo> targetMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(behaviorNodeIncludeNameList)) {

            // 1、保存使用的原子行为节点
            for (String behaviorNodeIncludeName : behaviorNodeIncludeNameList) {
                // 这里调用parseFile接口继续解析
                Path behaviorNodePath = Paths.get(processorDir, behaviorNodeIncludeName);
                File behaviorNodeFile = behaviorNodePath.toFile();
                String parserBehavior = dllLoadUtil.parserBehaviorMulti(behaviorNodeFile.toString());

                JSONArray jsonArray = JSON.parseArray(parserBehavior);
                jsonArray.forEach(e -> {
                    JSONObject parseObject = (JSONObject) e;
                    if (((JSONObject) e).containsKey("outerScriptBlock")) {
                        return;
                    }

                    String behaviorNodeName = parseObject.getString("nodeChineseName");
                    String nodeName = parseObject.getString("nodeName");
                    String script = parseObject.getString("scriptBlock");
                    if (!StringUtils.isEmpty(behaviorNodeName) && !StringUtils.isEmpty(nodeName) && !StringUtils.isEmpty(script)) {
                        MockMultipartFile file = new MockMultipartFile(behaviorNodeName, nodeName + ".txt", MediaType.APPLICATION_OCTET_STREAM_VALUE, script.getBytes());
                        // 上传minio
                        String url = minioUtils.uploadFile(file, minioConfig.getBucketNameModel(), FileUtils.randomFileNameByDate());

                        MAtomicActionDo mAtomicActionDo = new MAtomicActionDo();
                        mAtomicActionDo.setMinioPath(minioUtils.setModelBucketPath(url));
                        mAtomicActionDo.setJson(JSON.toJSONString(parseObject));
                        targetMap.put(nodeName, mAtomicActionDo);
                    }

                });
            }
        }

        // 2、将层级结构转换为actionJson.txt
        String actionJson = transferToActionJson(behaviorTreeName, behaviorTreeType, behaviorTreeNodes, targetMap, variableList, rawContent);

        // 3、保存行为树
        BehaviorCategoryAddForm behaviorCategoryAddForm = new BehaviorCategoryAddForm();
        behaviorCategoryAddForm.setType(BehaviorCategoryDataTypeEnum.BEHAVIOR.name());
        behaviorCategoryAddForm.setNodeType(BehaviorCategoryNodeTypeEnum.DATA.name());
        behaviorCategoryAddForm.setParentId(behaviorParentId);
        behaviorCategoryAddForm.setName(behaviorTreeName);
        behaviorCategoryAddForm.setBehaviorType(BehaviorTypeEnum.TREE.name());
        behaviorCategoryAddForm.setActionJson(actionJson);
        behaviorCategoryAddForm.setLabel(label);
        if (editMode) {
            MAtomicActionSchemeDo scheme = mAtomicActionSchemeService.getOne(
                    Wrappers.<MAtomicActionSchemeDo>lambdaQuery()
                            .select(MAtomicActionSchemeDo::getId, MAtomicActionSchemeDo::getSchemeType)
                            .eq(MAtomicActionSchemeDo::getId, id));
            behaviorCategoryAddForm.setId(id);
            Integer schemeType = scheme.getSchemeType();
            if (schemeType == null) {
                schemeType = VireConstant.SCHEME_TYPE_BEHAVIOR_TREE;
            }
            behaviorCategoryAddForm.setSchemeType(schemeType);
        }
        if (!StringUtils.isEmpty(zipPath)) {
            behaviorCategoryAddForm.setZipPath(zipPath);
        }
        if (minioFileId != null) {
            behaviorCategoryAddForm.setFileId(minioFileId);
        }
        addCategory(behaviorCategoryAddForm);
    }

    private static final Map<String, Integer> behaviorNodeTypeMap = new HashMap<String, Integer>() {
        {
            put("root", 0);
            put("parallel", 1);
            put("sequence", 2);
            put("selector", 3);
            put("inverter", 4);
            put("repeater", 5);
            put("negator", 6);
            put("succeeder", 7);
            put("behavior_node", 9);
            put("selector_with_memory", 10); // 记忆选择节点
            put("sequence_with_memory", 11); // 记忆顺序节点
            put("priority_selector", 12); // 优先选择节点
            put("weighted_random", 13); // 加权随机节点
        }
    };

    /**
     * 将引擎获取的behaviorTree转换为前端可识别的actionJson
     *
     * @param behaviorTree
     * @return
     */
    private String transferToActionJson(String behaviorTreeName, String behaviorTreeType, List<BehaviorTree.BehaviorNode> behaviorTree, Map<String, MAtomicActionDo> nameMinioPathMap, JSON rootVariables, String rawContent) {
        int order = 1;
        JSONObject data = new JSONObject();
        data.put("processorName", behaviorTreeName);
        data.put("processorType", behaviorTreeType);
        JSONArray nodes = new JSONArray();
        data.put("nodes", nodes);
        for (BehaviorTree.BehaviorNode node : behaviorTree) {
            JSONObject tmp = new JSONObject();
            tmp.put("nodeId", node.getId());
            tmp.put("parentId", "root".equals(node.getType()) ? "root" : node.getParentId());
            if ("root".equals(node.getType())) {
                tmp.put("variables", rootVariables);
                tmp.put("rawContent", rawContent);
            }
            tmp.put("nodeType", behaviorNodeTypeMap.get(node.getType()));
            tmp.put("order", order++);
            tmp.put("nodeIndex", 1);
            // 将上传
            if ("behavior_node".equals(node.getType())) {
                String name = node.getName();
                MAtomicActionDo mAtomicActionDo = nameMinioPathMap.get(name);
                if (Objects.isNull(mAtomicActionDo)) {
                    log.error("获取原子节点信息失败, {}", name);
                    throw new ServiceException("获取原子节点信息失败");
                }
                tmp.put("minioUrl", mAtomicActionDo.getMinioPath());
                JSONObject nodeJson = JSON.parseObject(mAtomicActionDo.getJson());
                tmp.put("nodeName", nodeJson.get("nodeName"));
                tmp.put("fileName", nodeJson.get("fileName"));
                tmp.put("nodeChineseName", nodeJson.get("nodeChineseName"));
                tmp.put("variables", nodeJson.get("variables"));
            }
            nodes.add(tmp);
        }
        return data.toJSONString();
    }

    private String checkBehaviorDir(String randomDir) {
        // 检查是否存在process.txt
        File tmpDir = new File(randomDir);
        File[] files = tmpDir.listFiles();
        if (ArrayUtil.isEmpty(files)) {
            throw new ServiceException("文件为空");
        }
        if (files.length != 1 || !files[0].isDirectory()) {
            throw new ServiceException("上传的压缩包只允许存在一个根目录");
        }
        File realTmpProcessorDir = files[0];
        Path path = Paths.get(realTmpProcessorDir.getPath(), "setup.txt");
        if (!FileUtil.exist(path.toAbsolutePath().toString())) {
            throw new ServiceException("不存在processor.txt, 请检查");
        }
        return realTmpProcessorDir.toString();
    }

    public static void main(String[] args) {
        String a = "  execute at_time 10 s absolute\n" +
                "      PLATFORM.Processor(\"task_mgr2\").TurnOn();\n" +
                "      PLATFORM.Processor(\"task_mgr1\").TurnOn();\n" +
                "   end_execute";
        Pattern pattern = Pattern.compile("PLATFORM\\.Processor\\(\"(?<name>[a-z0-9_].*)\"\\)\\.TurnOn\\(\\);");

        Matcher matcher = pattern.matcher(a);
        while (matcher.find()) {
            System.out.println(matcher.group("name"));
        }
    }

    /**
     * 修改原子行为数据
     *
     * @param id
     */
    public void updateAtomic(Long id, BehaviorCategoryAddForm addForm) {
        BehaviorCategory category = this.getOne(new LambdaQueryWrapper<BehaviorCategory>()
                .eq(BehaviorCategory::getName, addForm.getName())
                .eq(BehaviorCategory::getType, addForm.getType())
                .eq(BehaviorCategory::getNodeType, addForm.getNodeType()));

        List<MAtomicActionDo> actionDos = mAtomicActionService.list(new LambdaQueryWrapper<MAtomicActionDo>()
                .eq(MAtomicActionDo::getActionName, addForm.getName()));
        if (Objects.nonNull(category) && !CollectionUtils.isEmpty(actionDos)) {
            List<Long> ids = actionDos.stream().map(MAtomicActionDo::getId).collect(Collectors.toList());
            if (!category.getId().equals(id) || !ids.contains(id)) {
                throw new ServiceException("节点名称已存在");
            }
        }
        BehaviorCategory behaviorCategory = new BehaviorCategory();
        BeanUtil.copyProperties(addForm, behaviorCategory);
        this.update(behaviorCategory, new LambdaQueryWrapper<BehaviorCategory>().eq(BehaviorCategory::getId, id));

        MAtomicActionDo mAtomicActionDo = new MAtomicActionDo();
        mAtomicActionDo.setId(addForm.getId());
        mAtomicActionDo.setActionName(addForm.getActionName());
        mAtomicActionDo.setActionDesc(addForm.getActionDesc());
        mAtomicActionDo.setFileName(addForm.getFileName());
        mAtomicActionDo.setMinioPath(addForm.getMinioPath());
        mAtomicActionDo.setUseCondition(addForm.getUseCondition());
        mAtomicActionDo.setJson(addForm.getJson());
        mAtomicActionDo.setNodeType(addForm.getAtomicActionNodeType());

        mAtomicActionService.update(mAtomicActionDo, new LambdaQueryWrapper<MAtomicActionDo>().eq(MAtomicActionDo::getId, id));
    }

    /**
     * 校验名称重复
     *
     * @param name
     * @param type
     * @param nodeType
     * @return
     */
    public String checkName(String name, String type, String nodeType) {
        List<BehaviorCategory> behaviorCategories = this.list(new LambdaQueryWrapper<BehaviorCategory>()
                .like(BehaviorCategory::getName, name)
                .eq(BehaviorCategory::getType, type)
                .eq(BehaviorCategory::getNodeType, nodeType));
        if (CollectionUtils.isEmpty(behaviorCategories)) {
            return name;
        }

        return checkBehaviorName(name, behaviorCategories);
    }


    private String checkBehaviorName(String checkName, List<BehaviorCategory> behaviorCategories) {
        String tarName = null;
        for (int i = 0; i < 10000; i++) {
            List<String> nameList = behaviorCategories.stream().map(BehaviorCategory::getName).collect(Collectors.toList());
            String name = checkName + "_" + (i + 1);
            if (CollectionUtils.isEmpty(nameList) || !nameList.contains(checkName)) {
                tarName = checkName;
                break;
            }
            if (!nameList.contains(name)) {
                tarName = name;
                break;
            }
        }
        if (StringUtils.isEmpty(tarName)) {
            throw new ServiceException("行为节点名字为空");
        }
        return tarName;
    }

    public void export(BehaviorTreeScriptExportForm exportForm, HttpServletResponse response) {
        try {
            Long behaviorId = exportForm.getBehaviorId();
            MAtomicActionSchemeDo schemeDo = mAtomicActionSchemeService.getById(behaviorId);

            Long fileId = schemeDo.getFileId();
            InputStream is = minioFeignClient.downloadFile(fileId);

            MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
            fileInfoGetRequest.setIds(Collections.singletonList(fileId));

            JsonNode resultJsonNode = ResultHandleUtil.handle(() -> minioFeignClient.infos(fileInfoGetRequest), "获取文件信息失败");
            ArrayNode array = (ArrayNode) resultJsonNode;
            if (array.isEmpty()) {
                throw new ServiceException("获取文件异常");
            }
            String originalName = array.get(0).get("originalName").asText();

            Path path = Paths.get(LocalCacheUtil.actionLocalCachePath(), originalName.split("\\.")[0]);
            if (!path.toFile().exists()) {
                Files.createDirectories(path);
            }

            ServletOutputStream os = response.getOutputStream();
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(originalName, "UTF-8"));
            try (ZipInputStream zis = new ZipInputStream(is)) {
                BufferedInputStream bis = new BufferedInputStream(zis);
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    String name = entry.getName();
                    File file = new File(path.toString(), name);
                    if (entry.isDirectory()) {
                        file.mkdirs();
                    } else {
                        File parentFile = file.getParentFile();
                        if (!parentFile.exists()) {
                            parentFile.mkdirs();
                        }
                        try (FileOutputStream fos = new FileOutputStream(file.toString())) {
                            BufferedOutputStream bos = new BufferedOutputStream(fos);
                            byte[] buffer = new byte[1024 * 8];
                            int len;
                            while ((len = bis.read(buffer)) != -1) {
                                bos.write(buffer, 0, len);
                            }
                            bos.flush();
                        }
                    }
                    zis.closeEntry();
                }
            }
            ParallelUtil.zip(os, StandardCharsets.UTF_8, true, pathName -> true, new File(path.toFile().listFiles()[0].toString()));

            os.flush();
            os.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取行为 map
     *
     * @param behaviorIdList 行为 ID
     * @return 行为 map； key : 行为 ID；value : 行为实体
     */
    public Map<Long, BehaviorCategoryDTO> selectMapBehaviorByIdList(List<Long> behaviorIdList) throws IOException {
        List<BehaviorCategory> behaviorCategories;
        if (CollUtil.isEmpty(behaviorIdList)) {
            behaviorCategories = list();
        } else {
            behaviorCategories = listByIds(behaviorIdList);
        }
        if (CollUtil.isEmpty(behaviorCategories)) {
            return Collections.emptyMap();
        }
        behaviorIdList = behaviorCategories.stream().map(BehaviorCategory::getId).collect(Collectors.toList());
        Map<Long, MAtomicActionSchemeDo> actionSchemeMap = mAtomicActionSchemeService.selectMapByBehaviorIdList(behaviorIdList);
        Map<Long, BehaviorCategoryDTO> resultMap = new HashMap<>();
        BehaviorCategoryDTO behaviorCategoryVO;
        for (BehaviorCategory behaviorCategory : behaviorCategories) {
            behaviorCategoryVO = BeanUtil.toBean(behaviorCategory, BehaviorCategoryDTO.class);
            if (actionSchemeMap.containsKey(behaviorCategoryVO.getId())) {
                MAtomicActionSchemeDo mAtomicActionSchemeDo = actionSchemeMap.get(behaviorCategoryVO.getId());
                InputStream inputStream = minioUtils.getFileInputStream(mAtomicActionSchemeDo.getFileUrl());
                String content = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
                behaviorCategoryVO.setContent(content);
                behaviorCategoryVO.setProcessorName(mAtomicActionSchemeDo.getName());
            }
            resultMap.put(behaviorCategory.getId(), behaviorCategoryVO);
        }
        return resultMap;
    }

    @Transactional(rollbackFor = Exception.class)
    public void uploadBatchBehaviorTree(Long parentId, String label, MultipartFile[] files) {
        List<String> fileNameList = Arrays.stream(files).map(MultipartFile::getOriginalFilename).collect(Collectors.toList());
        validateFile(fileNameList);
        for (MultipartFile multipartFile : files) {
            uploadBehaviorTree(parentId, label, multipartFile);
        }
    }

    private void validateFile(List<String> fileNameList) {
        List<String> nullFileName = fileNameList.stream().filter(StrUtil::isBlank).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(nullFileName)) {
            throw new ServiceException("上传的文件名称为空");
        }
        List<String> notZipFileName = fileNameList.stream().filter(item -> !item.endsWith(".zip")).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(notZipFileName)) {
            throw new ServiceException("不支持的文件类型，请选择zip文件上传");
        }
    }

    private BehaviorCategory validateNameExist(String type, Long parentId, String name, String nodeType) {
        LambdaQueryWrapper<BehaviorCategory> queryWrapper = Wrappers.lambdaQuery(BehaviorCategory.class)
                .eq(BehaviorCategory::getType, type)
                .eq(BehaviorCategory::getParentId, parentId)
                .eq(BehaviorCategory::getName, name)
                .eq(BehaviorCategory::getIsDeleted, CommonConstants.FALSE);

        List<BehaviorCategory> behaviorCategories = list(queryWrapper);
        if (CollUtil.isEmpty(behaviorCategories)) {
            return null;
        }

        if (BehaviorCategoryConstant.BEHAVIOR_CATEGORY.contains(type) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(nodeType)) {
            return behaviorCategories.get(0);
        }
        throw new ServiceException(String.format("节点名称%s重复，请修改后添加", name));
    }

    private BehaviorCategory validateParentExist(Long parentId) {
        if (parentId.equals(0L)) {
            return null;
        }
        return validateExist(parentId, "父级节点不存在");
    }

    private BehaviorCategory validateExist(Long id, String errorMessage) {
        BehaviorCategory behaviorCategory = getById(id);
        if (ObjectUtil.isNull(behaviorCategory)) {
            throw new ServiceException(errorMessage);
        }
        return behaviorCategory;
    }

    public BehaviorCategoryDTO getByName(String name) throws IOException {
        LambdaQueryWrapper<BehaviorCategory> queryWrapper = Wrappers.lambdaQuery(BehaviorCategory.class)
                .eq(BehaviorCategory::getName, name);
        BehaviorCategory behaviorCategory = getOne(queryWrapper);
        if (ObjectUtil.isNull(behaviorCategory)) {
            throw new ServiceException("该行为不存在:" + name);
        }
        BehaviorCategoryDTO behaviorCategoryDTO = BeanUtil.toBean(behaviorCategory, BehaviorCategoryDTO.class);
        MAtomicActionSchemeDo actionSchemeDo = mAtomicActionSchemeService.getById(behaviorCategory.getId());
        InputStream inputStream = minioUtils.getFileInputStream(actionSchemeDo.getFileUrl());
        String content = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        behaviorCategoryDTO.setContent(content);
        behaviorCategoryDTO.setProcessorName(actionSchemeDo.getName());
        return behaviorCategoryDTO;
    }
}
