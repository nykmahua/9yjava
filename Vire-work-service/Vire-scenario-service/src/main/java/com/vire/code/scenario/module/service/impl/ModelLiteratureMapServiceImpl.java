package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.ModelLiteratureAddForm;
import com.vire.code.scenario.module.entity.form.ModelLiteratureLinkAddForm;
import com.vire.code.scenario.module.entity.form.ModelLiteratureRemoveLinkForm;
import com.vire.code.scenario.module.entity.form.ResourceAddForm;
import com.vire.code.scenario.module.entity.model.ModelLibraryCommit;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLiteratureMap;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.entity.vo.ModelLiteratureMapVo;
import com.vire.code.scenario.module.entity.vo.ResourceBatchAddResultDto;
import com.vire.code.scenario.module.entity.vo.literature.LiteratureRelevanceVO;
import com.vire.code.scenario.module.enums.ResourceTypeEnum;
import com.vire.code.scenario.module.mapper.ModelLibraryMapper;
import com.vire.code.scenario.module.mapper.ModelLiteratureMapMapper;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.service.IModelLiteratureMapService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.service.IResourceService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/6 10:33
 */
@Service
public class ModelLiteratureMapServiceImpl extends ServiceImpl<ModelLiteratureMapMapper, ModelLiteratureMap> implements IModelLiteratureMapService {

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IModelLibraryService modelLibraryService;
    @Autowired
    private ParaModuleMapper paraModuleMapper;

    @Autowired
    private IParaModuleService paraModuleService;

    @Autowired
    private ModelLibraryMapper modelLibraryMapper;

    /**
     * 模型与文献的缓存
     */
    private static final Map<String, List<ModelLiteratureMap>> cache = new ConcurrentHashMap<>();

    @Override
    public List<ModelLiteratureMapVo> literaturesByModelId(Long modelId) {
        List<ModelLiteratureMap> maps = list(new LambdaUpdateWrapper<ModelLiteratureMap>()
                .eq(ModelLiteratureMap::getModelId, modelId)
                .eq(ModelLiteratureMap::getIsDeleted, CommonConstants.FALSE));

        Set<Long> literatureIds = maps.stream().map(ModelLiteratureMap::getLiteratureId).collect(Collectors.toSet());
        Map<Long, Resource> literatureMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(literatureIds)) {
            literatureMap.putAll(resourceService.listByIds(literatureIds).stream().collect(Collectors.toMap(Resource::getId, a -> a)));
        }
        return maps.stream()
                .filter(a -> literatureMap.containsKey(a.getLiteratureId()))
                .map(map -> {
                    ModelLiteratureMapVo modelLiteratureMapVo = BeanUtil.copyProperties(map, ModelLiteratureMapVo.class);
                    Resource resource = literatureMap.get(map.getLiteratureId());
                    modelLiteratureMapVo.read(resource);
                    return modelLiteratureMapVo;
                }).sorted(Comparator.comparing(ModelLiteratureMapVo::getLevel)).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addLiteraturesAndLinkModel(ParaModule paraModule, ModelLiteratureAddForm addForm) {
        String modelUniqueId = paraModule.getUniqueId();
        String libraryUniqueId = paraModule.getLibraryUniqueId();
        String module = paraModule.getModule();
        List<MultipartFile> files = addForm.getFiles();
        if (CollectionUtil.isEmpty(files)) {
            return "";
        }
        Long modelId = addForm.getModelId();
        if (Objects.isNull(modelId)) {
            return "";
        }
        // 组成添加参数
        ResourceAddForm resourceAddForm = new ResourceAddForm();
        resourceAddForm.setType(ResourceTypeEnum.LITERATURE.getCode());
        resourceAddForm.setFile(files.toArray(new MultipartFile[]{}));
        resourceAddForm.setLevel(addForm.getLevel());
        resourceAddForm.setClassify(addForm.getClassify());
        ResourceBatchAddResultDto resultDto = resourceService.addResource(resourceAddForm, LoginUtil.currentUserId());
        List<ResourceBatchAddResultDto.ResourceAddResultInfoVo> addList = resultDto.getAddList();

        // 进行link
        List<ModelLiteratureMap> linkList = addList.stream().map(entity -> {
            ModelLiteratureMap modelLiteratureMap = new ModelLiteratureMap();
            modelLiteratureMap.setModelId(modelId);
            modelLiteratureMap.setLiteratureId(entity.getId());
            modelLiteratureMap.setModelUniqueId(modelUniqueId);
            modelLiteratureMap.setLibraryUniqueId(libraryUniqueId);
            return modelLiteratureMap;
        }).collect(Collectors.toList());
        linkList.addAll(resultDto.getDuplicateIds().stream().map(id -> {
            ModelLiteratureMap modelLiteratureMap = new ModelLiteratureMap();
            modelLiteratureMap.setModelId(modelId);
            modelLiteratureMap.setLiteratureId(id);
            modelLiteratureMap.setModelUniqueId(modelUniqueId);
            modelLiteratureMap.setLibraryUniqueId(libraryUniqueId);
            return modelLiteratureMap;
        }).collect(Collectors.toList()));

        LambdaQueryWrapper<ModelLiteratureMap> wrapper = new LambdaQueryWrapper<ModelLiteratureMap>()
                .eq(ModelLiteratureMap::getModelId, modelId)
                .eq(ModelLiteratureMap::getIsDeleted, CommonConstants.FALSE);
        Set<Long> literatureIdSet = list(wrapper).stream().map(ModelLiteratureMap::getLiteratureId).collect(Collectors.toSet());
        linkList = linkList.stream().filter(a -> !literatureIdSet.contains(a.getLiteratureId())).collect(Collectors.toList());

        String commitMsg = "添加文献关联【" + paraModule.getModule() + "】";
//        ModelLibraryCommit lastCommit = modelLibraryService.lastCommit(libraryUniqueId);
        ModelLibraryCommit commit = modelLibraryService.addCommit(libraryUniqueId, commitMsg);
        Long commitId = commit.getId();

        linkList.forEach(a -> a.setStartCommitId(commitId));
        saveBatch(linkList);
        if (StringUtils.isNotBlank(resultDto.getDuplicateMessage())) {
            return "系统中已存在同名文件，请关联该文档或重命名后上传";
        } else {
            return resultDto.getDuplicateMessage();
        }
    }

    /**
     * 1. 移除现有关联
     * 2. 添加关联
     *
     * @param addForm
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addModelLiteratureMap(ParaModule paraModule, ModelLiteratureLinkAddForm addForm) {
        String module = paraModule.getModule();
        String libraryUniqueId = paraModule.getLibraryUniqueId();
        String modelUniqueId = paraModule.getUniqueId();

        Long modelId = addForm.getModelId();
        if (Objects.isNull(modelId)) {
            return;
        }
        List<Long> literatureIds = addForm.getLiteratureIds();
        if (CollectionUtil.isEmpty(literatureIds)) {
            literatureIds = Collections.emptyList();
        }
        List<ModelLiteratureMap> links = literatureIds.stream().map(literatureId -> {
            ModelLiteratureMap modelLiteratureMap = new ModelLiteratureMap();
            modelLiteratureMap.setLiteratureId(literatureId);
            modelLiteratureMap.setModelId(modelId);
            modelLiteratureMap.setModelUniqueId(modelUniqueId);
            modelLiteratureMap.setLibraryUniqueId(libraryUniqueId);
            return modelLiteratureMap;
        }).collect(Collectors.toList());

        String commitMsg = "更新模型关联的文献【" + paraModule.getModule() + "】";
//        ModelLibraryCommit lastCommit = modelLibraryService.lastCommit(libraryUniqueId);
        Long lastCommitId = modelLibraryService.lastCommitId(libraryUniqueId);
        ModelLibraryCommit commit = modelLibraryService.addCommit(libraryUniqueId, commitMsg);
        Long commitId = commit.getId();

        // 清除数据库已有的
        ModelLiteratureMap update = new ModelLiteratureMap();
        update.setEndCommitId(lastCommitId);
        update.setIsDeleted(CommonConstants.TRUE);
        update(update, new LambdaQueryWrapper<ModelLiteratureMap>()
                .eq(ModelLiteratureMap::getModelId, paraModule.getId())
                .eq(ModelLiteratureMap::getIsDeleted, CommonConstants.FALSE));

        // 落数据库
        links.forEach(a -> a.setStartCommitId(commitId));
        saveBatch(links);
    }


    @Override
    public void removeModelLiteratureMap(ParaModule paraModule, ModelLiteratureRemoveLinkForm removeForm) {
        String libraryUniqueId = paraModule.getLibraryUniqueId();
        Long modelId = removeForm.getModelId();
        if (Objects.isNull(modelId)) {
            return;
        }
        List<Long> literatureIds = removeForm.getLiteratureIds();
        if (CollectionUtil.isEmpty(literatureIds)) {
            return;
        }

        String commitMsg = "移除模型库关联的文献【" + paraModule.getModule() + "】";
//        ModelLibraryCommit lastCommit = modelLibraryService.lastCommit(libraryUniqueId);
        Long lastCommitId = modelLibraryService.lastCommitId(libraryUniqueId);
        // 创建一次模型库的提交
        modelLibraryService.addCommit(libraryUniqueId, commitMsg);

        // 清除数据库已有的
        ModelLiteratureMap update = new ModelLiteratureMap();
        update.setEndCommitId(lastCommitId);
        update.setIsDeleted(CommonConstants.TRUE);
        update(update, new LambdaQueryWrapper<ModelLiteratureMap>()
                .eq(ModelLiteratureMap::getModelId, paraModule.getId())
                .in(ModelLiteratureMap::getLiteratureId, literatureIds)
                .eq(ModelLiteratureMap::getIsDeleted, CommonConstants.FALSE));
    }

    @Override
    public void literatureRemoveCheck(Long literatureId, String literatureName) {
        Long modelId = null;
        Page<ModelLiteratureMap> page = this.baseMapper.selectPage(new Page<>(1, 1),
                new LambdaQueryWrapper<ModelLiteratureMap>()
                        .eq(ModelLiteratureMap::getLiteratureId, literatureId)
                        .eq(ModelLiteratureMap::getIsDeleted, CommonConstants.FALSE));
        List<ModelLiteratureMap> records = page.getRecords();
        if (CollectionUtil.isNotEmpty(records)) {
            modelId = records.get(0).getModelId();
        }

        if (Objects.nonNull(modelId)) {
            ParaModule paraModule = paraModuleMapper.selectById(modelId);
            if (Objects.nonNull(paraModule)) {
                Long libraryId = paraModule.getLibraryId();
                ModelLibrary library = modelLibraryMapper.selectById(libraryId);
                if (Objects.nonNull(library)) {
                    throw new ServiceException(String.format("模型库【%s】/模型【%s】引用了文献【%s】，禁止删除",
                            library.getName(), paraModule.getModule(), literatureName));
                }
            }
        }
    }

    private List<ModelLiteratureMap> selectListByLiteratureId(Long literatureId) {
        return selectListByLiteratureId(Collections.singletonList(literatureId));
    }

    private List<ModelLiteratureMap> selectListByLiteratureId(List<Long> literatureIdList) {
        LambdaQueryWrapper<ModelLiteratureMap> queryWrapper = Wrappers.lambdaQuery(ModelLiteratureMap.class)
                .in(ModelLiteratureMap::getLiteratureId, literatureIdList);
        return list(queryWrapper);
    }

    @Override
    public List<LiteratureRelevanceVO> getRelevanceModel(Long literatureId) {
        List<ModelLiteratureMap> modelLiteratureMaps = selectListByLiteratureId(literatureId);
        if (CollUtils.isEmpty(modelLiteratureMaps)) {
            return null;
        }
        List<Long> modelIdList = CollUtils.mapToList(modelLiteratureMaps, ModelLiteratureMap::getModelId);
        List<ParaModule> paraModules = paraModuleService.listByIds(modelIdList);
        return paraModules.stream().map(item -> {
            LiteratureRelevanceVO literatureRelevanceVO = new LiteratureRelevanceVO();
            literatureRelevanceVO.setModelId(item.getId());
            literatureRelevanceVO.setModelName(item.getModule());
            return literatureRelevanceVO;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<Long, List<LiteratureRelevanceVO>> selectMapByResourceId(List<Long> resourceIdList) {
        List<ModelLiteratureMap> modelLiteratureMapList = selectListByLiteratureId(resourceIdList);
        if (CollUtils.isEmpty(modelLiteratureMapList)) {
            return Collections.emptyMap();
        }
        Set<Long> modelIdSet = CollUtils.mapToSet(modelLiteratureMapList, ModelLiteratureMap::getModelId);
        List<ParaModule> paraModules = paraModuleService.listByIds(modelIdSet);
        Map<Long, ParaModule> paraModuleMap = CollUtils.listToMap(paraModules, ParaModule::getId);

        Map<Long, List<ModelLiteratureMap>> literatureMap = CollUtils.groupBy(modelLiteratureMapList, ModelLiteratureMap::getLiteratureId);
        Map<Long,List<LiteratureRelevanceVO>> resultMap = new HashMap<>();
        for (Map.Entry<Long, List<ModelLiteratureMap>> entry : literatureMap.entrySet()) {
            Long key = entry.getKey();
            List<ModelLiteratureMap> value = entry.getValue();
            List<LiteratureRelevanceVO> collect = value.stream().map(item -> {
                LiteratureRelevanceVO literatureRelevanceVO = new LiteratureRelevanceVO();
                literatureRelevanceVO.setModelId(item.getModelId());
                if (paraModuleMap.containsKey(item.getModelId())) {
                    ParaModule paraModule = paraModuleMap.get(item.getModelId());
                    literatureRelevanceVO.setModelName(paraModule.getModule());
                }
                return literatureRelevanceVO;
            }).collect(Collectors.toList());
            resultMap.put(key,collect);
        }
        return resultMap;
    }
}
