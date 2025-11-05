package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.HexUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.BaseException;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.constant.ModelCategoryConstant;
import com.vire.code.scenario.module.constant.NumConstant;
import com.vire.code.scenario.module.entity.convert.IModelCategoryFormConvert;
import com.vire.code.scenario.module.entity.convert.para.IParaModuleConvert;
import com.vire.code.scenario.module.entity.form.ModelCategoryAddForm;
import com.vire.code.scenario.module.entity.form.ModelCategoryVisibilityForm;
import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.model.ModelLibraryCommit;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormTreeVo;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.enums.ModelCategoryEnum;
import com.vire.code.scenario.module.enums.ParaModuleIsCurUseVersionEnum;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.mapper.ModelCategoryFormMapper;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.service.IModelCategoryFormService;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.utils.ModelImportUtil;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class ModelCategoryFormServiceImpl extends ServiceImpl<ModelCategoryFormMapper, ModelCategoryForm> implements IModelCategoryFormService {

    @Autowired
    IModelCategoryFormConvert modelCategoryFormConvert;

    @Autowired
    IParaModuleService paraModuleService;

    @Autowired
    private ParaModuleMapper paraModuleMapper;

    @Autowired
    IParaModuleConvert paraModuleConvert;

    @Autowired
    private IModelLibraryService modelLibraryService;

    @Override
    public ModelCategoryForm topCategory(Long libraryId) {
        List<ModelCategoryForm> list = list(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getParentId, 0L));
        if (CollectionUtil.isEmpty(list)) {
            throw new ServiceException("未找到模型库的顶层体系分类");
        }
        return list.get(0);
    }

    /**
     * 模型树
     * 1.查询topId模型
     * 2.处理分类树
     * 3.拼接模型分类下面的实例模型
     * 4.内存处理搜索框模糊搜索
     *
     * @param modelTreeForm 筛选条件
     * @return ModelCategoryFormTreeVo
     * @author madan
     * @date 2023/3/22 18:51
     */
    @Override
    public List<ModelCategoryFormTreeVo> modelTree(ModelTreeForm modelTreeForm) {
        //1.查询topId模型
        ModelCategoryForm categoryFormTop = this.getOne(new QueryWrapper<ModelCategoryForm>().lambda()
                .eq(ModelCategoryForm::getCategoryId, modelTreeForm.getTopId())
                .eq(ModelCategoryForm::getLibraryId, modelTreeForm.getLibraryId())
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));

        //2.处理分类树
        List<ModelCategoryFormTreeVo> modelCategoryFormTree = getModelCategoryFormTree(modelTreeForm, categoryFormTop, true);
        if (modelCategoryFormTree == null) return null;
        //3.拼接模型分类下面的实例模型
        modelCategoryFormTree = handleParaModuleToTree(modelTreeForm, categoryFormTop, modelCategoryFormTree, modelTreeForm.getTopId());
        if (StringUtils.isBlank(modelTreeForm.getPlatformSelect())) {
            return modelCategoryFormTree;
        } else {
            //4.内存处理搜索框模糊搜索
            List<ModelCategoryFormTreeVo> tree = new ArrayList<>();
            if (!CollectionUtils.isEmpty(modelCategoryFormTree)) {
                for (ModelCategoryFormTreeVo categoryFormTreeVo : modelCategoryFormTree) {
                    ModelCategoryFormTreeVo matchingNodes = findMatchingNodes(categoryFormTreeVo, modelTreeForm.getPlatformSelect());
                    if (Objects.nonNull(matchingNodes)) {
                        tree.add(matchingNodes);
                    }
                }
            }
            return tree;
        }
    }

    @Override
    public Map<String, Object> categoryMap() {
        Map<String, Object> sysMap;
        try {
            sysMap = ModelImportUtil.GetModelSysMap();
            sysMap.entrySet().forEach(a -> {
                String s = a.getValue().toString();
                String[] split = s.split("\\.");
                a.setValue(split[split.length - 1]);
            });
        } catch (Throwable e) {
            log.error("获取模型映射关系失败", e);
            sysMap = new HashMap<>();
        }
        sysMap.put("WSF_PLATFORM", "通用平台");
        return sysMap;
    }

    @Override
    public boolean isKeyword(String moduleName) {
        return categoryMap().containsKey(moduleName);
    }

    /**
     * @param showIntegrationClassification
     * @param libraryId
     * @return
     */
    @Override
    public ModelCategoryForm findIntegrationCategory(String showIntegrationClassification, Long libraryId) {
        List<ModelCategoryForm> tmpList = list(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsIntegration, CommonConstants.TRUE)
                .eq(ModelCategoryForm::getShowPath, showIntegrationClassification));
        if (CollectionUtil.isEmpty(tmpList)) {
            log.error("未找到集成模型分类, classification:{}, libraryId:{}", showIntegrationClassification, libraryId);
            throw new ServiceException("未找到集成模型分类");
        }
        return tmpList.get(0);
    }

    private ModelCategoryFormTreeVo findMatchingNodes(ModelCategoryFormTreeVo categoryFormTreeVo, String platformSelect) {
        if (categoryFormTreeVo.getName().contains(platformSelect)) {
            return cloneTree(categoryFormTreeVo);
        }
        ModelCategoryFormTreeVo newCategoryFormTreeVo = BeanUtil.copyProperties(categoryFormTreeVo, ModelCategoryFormTreeVo.class);
        newCategoryFormTreeVo.setChildren(null);

        ArrayList<ModelCategoryFormTreeVo> children = categoryFormTreeVo.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (ModelCategoryFormTreeVo child : children) {
                ModelCategoryFormTreeVo matchedChild = findMatchingNodes(child, platformSelect);
                if (matchedChild != null) {
                    newCategoryFormTreeVo.addChild(matchedChild);
                }
            }
        }

        try {
            if (CollectionUtils.isEmpty(newCategoryFormTreeVo.getChildren())) {
                return null;
            } else {
                return cloneTree(newCategoryFormTreeVo);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private ModelCategoryFormTreeVo cloneTree(ModelCategoryFormTreeVo categoryFormTreeVo) {
        ModelCategoryFormTreeVo newCategoryFormTreeVo = BeanUtil.copyProperties(categoryFormTreeVo, ModelCategoryFormTreeVo.class);
        newCategoryFormTreeVo.setChildren(null);

        ArrayList<ModelCategoryFormTreeVo> children = categoryFormTreeVo.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (ModelCategoryFormTreeVo child : children) {
                ModelCategoryFormTreeVo cloneChild = cloneTree(child);
                newCategoryFormTreeVo.addChild(cloneChild);
            }
        }
        return newCategoryFormTreeVo;
    }


    /**
     * 新建的模型的模型树
     *
     * @param modelTreeForm
     * @return java.util.List<com.vire.code.entity.vo.ModelCategoryFormTreeVo>
     * @author tangfh
     * @date 2024/3/29 17:27
     */
    @Override
    public List<ModelCategoryFormTreeVo> modelCategoryTree(ModelTreeForm modelTreeForm) {
        //获取top分类元素
        ModelCategoryForm categoryFormTop = this.getOne(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getCategoryId, modelTreeForm.getTopId()));

        //处理分类树
        return getModelCategoryFormTree(modelTreeForm, categoryFormTop, false);
    }

    /**
     * 处理分类树[1查询数据库符合条件的集合 2构建分类树 ]
     *
     * @param modelTreeForm
     * @return
     */
    private List<ModelCategoryFormTreeVo> getModelCategoryFormTree(ModelTreeForm modelTreeForm, ModelCategoryForm categoryFormTop, Boolean isNeedIcon) {
        // 1查询数据库符合条件的集合
        //设置分类过滤条件:传为空数组时则不过滤,传空对象时设置默认过滤值,传其他数组则过滤数组
        boolean filterListFlag = true;
        if (CollectionUtils.isEmpty(modelTreeForm.getFilterList())) {
            if (Objects.nonNull(modelTreeForm.getFilterList()) && modelTreeForm.getFilterList().size() == 0) {
                filterListFlag = false;
            } else {
                modelTreeForm.setFilterList(Collections.singletonList(ModelCategoryEnum.WEAPON_MODEL.getMsg()));
            }
        }

        // 查询模型库的分类
        LambdaQueryWrapper<ModelCategoryForm> queryWrapper = new QueryWrapper<ModelCategoryForm>().lambda()
                .notIn(filterListFlag, ModelCategoryForm::getCategoryName, modelTreeForm.getFilterList())
                .eq(ModelCategoryForm::getLibraryId, modelTreeForm.getLibraryId())
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE);
        if (modelTreeForm.isFilterVisible()) {
            queryWrapper.eq(ModelCategoryForm::getVisibility, CommonConstants.TRUE);
        }
        List<ModelCategoryForm> moduleCategoryFormList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(moduleCategoryFormList)) return null;

        //2 构建分类树
        //映射树模型集合
        List<ModelCategoryFormTreeVo> modelCategoryFormList = moduleCategoryFormList.stream().map(modelCategory -> {
            ModelCategoryFormTreeVo node = new ModelCategoryFormTreeVo();
            node.setId(modelCategory.getCategoryId());
            node.setParentId(modelCategory.getParentId());
            node.setName(modelCategory.getCategoryName());

            if (isNeedIcon) {
                if (Objects.nonNull(HexUtil.decodeHex(modelCategory.getIcon()))) {
                    node.setIcon(new String(HexUtil.decodeHex(modelCategory.getIcon())));
                }
            }
            node.setIsLastNode(false);
            node.setCurrentCategory(modelCategory.getCurrentCategory());
            node.setType(modelCategory.getType());
            node.setPath(modelCategory.getEnginePath());
            node.setVisibility(modelCategory.getVisibility());
            node.setLabel(modelCategory.getLabel());
            return node;
        }).collect(Collectors.toList());

        List<ModelCategoryFormTreeVo> trees = new ArrayList<>();
        //处理父级路径
        String baseName = "";
        if (Objects.nonNull(categoryFormTop)) {
            baseName = categoryFormTop.getCategoryName() + ".";
        }
        //递归查找子集
        for (ModelCategoryFormTreeVo treeNode : modelCategoryFormList) {
            if (!String.valueOf(modelTreeForm.getTopId()).equals(String.valueOf(treeNode.getParentId()))) {
                continue;
            }
            // 根节点
            treeNode.setParentPath(baseName + treeNode.getName());
            if (containFilterItem(treeNode.getPath())) {
                continue;
            }
            trees.add(findChildren(treeNode, modelCategoryFormList));
        }
        trees.sort(ModelCategoryConstant.comparator);
        return trees;
    }

    private static boolean containFilterItem(String parentPath) {
        // 平台排除武器平台下的分类
        // 组件排除其他组件.天线模式
        if (StringUtils.isEmpty(parentPath)) {
            return false;
        }
        return parentPath.contains("其他组件.天线模式");
    }

    /**
     * 分类递归查找分类树子节点
     *
     * @param treeNodes
     * @return
     */
    private static ModelCategoryFormTreeVo findChildren(ModelCategoryFormTreeVo treeNode, List<ModelCategoryFormTreeVo> treeNodes) {
        for (ModelCategoryFormTreeVo it : treeNodes) {
            if (!String.valueOf(treeNode.getId()).equals(String.valueOf(it.getParentId()))) {
                continue;
            }
            if (treeNode.getChildren() == null) {
                treeNode.setChildren(new ArrayList<>());
            }
            it.setParentPath(treeNode.getParentPath() + "." + it.getName());
            if (containFilterItem(it.getPath())) {
                continue;
            }
            treeNode.add(findChildren(it, treeNodes));
        }
        // 这里获取到treeNode的children
        ArrayList<ModelCategoryFormTreeVo> children = treeNode.getChildren();
        if (CollectionUtil.isNotEmpty(children)) {
            treeNode.getChildren().sort(ModelCategoryConstant.comparator);
            treeNode.getChildren().sort(ModelCategoryConstant.categoryNameComparator);
        }
        return treeNode;
    }

    /**
     * 拼接模型分类下面的实例模型[1 查询符合条件的模型 2拼接模型子节点]
     *
     * @author madan
     * @date 2023/3/22 18:51
     */
    private List<ModelCategoryFormTreeVo> handleParaModuleToTree(ModelTreeForm modelTreeForm, ModelCategoryForm categoryForm,
                                                                 List<ModelCategoryFormTreeVo> modelCategoryFormTreeVos,
                                                                 Long topId) {
        // 查询符合条件的模型
        // 模型列表根据名称进行排序
        List<ParaModule> paraModuleList = paraModuleMapper.selectSimpleList(modelTreeForm.getSideSelect(), modelTreeForm.getLibraryId());
        // 过滤 武器平台、其他组件.天线模式
        paraModuleList = paraModuleList.stream().filter(module -> !StringUtils.isBlank(module.getClassification())).collect(Collectors.toList());

        //2拼接模型子节点
        //映射树模型集合
        List<ModelCategoryFormTreeVo> paraNodeVos = paraModuleList.stream().map(paraModule -> {
            ModelCategoryFormTreeVo nodeVo = new ModelCategoryFormTreeVo();

            nodeVo.setParentPath(paraModule.getClassification());

            nodeVo.setName(paraModule.getModule());
            nodeVo.setId(paraModule.getId());
            if (Objects.nonNull(HexUtil.decodeHex(paraModule.getIcon()))) {
                nodeVo.setIcon(new String(Base64.getEncoder().encode(HexUtil.decodeHex(paraModule.getIcon()))));
            }
            nodeVo.setState(paraModule.getState());
            nodeVo.setImage(paraModule.getImage());
            nodeVo.setSide(paraModule.getSide());
            nodeVo.setIsLastNode(true);
            nodeVo.setDescribed(paraModule.getDescribed());
            nodeVo.setCreatedBy(paraModule.getCreatedBy());
            nodeVo.setCreatedTime(paraModule.getCreatedTime());
            return nodeVo;
        }).collect(Collectors.toList());

        //处理base路径,顶级父路径默认为空字符串,不是顶级时,把父级路径加上
        String basePath = "";
        if (Objects.nonNull(categoryForm) && categoryForm.getParentId() != 0) {
            ModelCategoryForm one = this.getOne(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getCategoryId, categoryForm.getParentId()));
            basePath = getBaseShowPath(one);
        }
        basePath = StringUtils.isBlank(basePath) ? basePath : basePath + ".";
        //通过parentPath拼接分类树的最后一个模型节点
        return this.handleParaModule(modelCategoryFormTreeVos, paraNodeVos, basePath, topId);
    }

    /**
     * 通过parentPath拼接分类树的最后一个模型节点
     *
     * @author madan
     * @date 2023/3/22 18:51
     */
    private ArrayList<ModelCategoryFormTreeVo> handleParaModule(List<ModelCategoryFormTreeVo> modelCategoryFormTreeVos,
                                                                List<ModelCategoryFormTreeVo> paraNodeVos,
                                                                String parentPath,
                                                                Long topId) {

        ArrayList<ModelCategoryFormTreeVo> filteredList = new ArrayList<>();

        for (ModelCategoryFormTreeVo categoryFormTreeVo : modelCategoryFormTreeVos) {
            ArrayList<ModelCategoryFormTreeVo> children = categoryFormTreeVo.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                categoryFormTreeVo.setChildren(children);
            }

            ArrayList<ModelCategoryFormTreeVo> tmpChildren = this.handleParaModule(categoryFormTreeVo.getChildren(), paraNodeVos, parentPath, topId);

            // 添加模型列表
            ArrayList<ModelCategoryFormTreeVo> currentModelList = new ArrayList<>();
            for (ModelCategoryFormTreeVo paraNodeVo : paraNodeVos) {
                String showPath = parentPath + categoryFormTreeVo.getParentPath();
                String tmpShowPath = paraNodeVo.getParentPath();
                if (showPath.equals(tmpShowPath)) {
                    paraNodeVo.setPath(categoryFormTreeVo.getPath());
                    currentModelList.add(paraNodeVo);
                }
            }
            tmpChildren.addAll(currentModelList);

            // 平台列表, 如果当前节点下没有任何子节点, 则不将该节点展示出来
            if (Long.valueOf(ModelCategoryEnum.MODEL.getCode()).equals(topId) && CollectionUtil.isEmpty(tmpChildren)) {
                continue;
            }
            categoryFormTreeVo.setChildren(tmpChildren);
            filteredList.add(categoryFormTreeVo);
        }

        return filteredList;
    }

    @Override
    public List<ParaModuleVo> getModelsByLastCategory(Long categoryId) {
        List<ModelCategoryForm> categoryForms = this.list(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getCategoryId, categoryId));
        if (Objects.isNull(categoryForms)) {
            throw new BaseException(SystemErrorType.ARGUMENT_NOT_VALID, "id没有对应数据");
        }
        //获取该分类的父路径
        String basePath = getBasePath(categoryForms.get(NumConstant.ZERO));
        String showPath = getBaseShowPath(categoryForms.get(NumConstant.ZERO));
        //通过parentPath拼接分类树的最后一个模型节点
        List<ParaModule> paraModules = paraModuleService.list(new QueryWrapper<ParaModule>().lambda()
                .eq(ParaModule::getClassification, basePath)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .eq(ParaModule::getIsCurUseVersion, ParaModuleIsCurUseVersionEnum.YES.getCode()));
        List<ParaModuleVo> paraModuleVos = this.paraModuleConvert.sourceToTarget(paraModules);
        paraModuleVos.forEach(a -> a.setClassification(showPath));
        return paraModuleVos;
    }

    @Override
    public List<ModelCategoryFormVo> findByParentId(Long parentId) {

        return modelCategoryFormConvert.sourceToTarget(this.list(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getParentId, parentId)));
    }

    @Override
    public List<ModelCategoryFormVo> findAllModelType(Long libraryId) {
        ModelCategoryForm category = findCategory(libraryId, null, GlobalConst.DEFAULT_PLATFORM_ENGINE, 1L);
        if (Objects.isNull(category)) {
            throw new ServiceException("未找到模型库的平台模型分类");
        }
        List<ModelCategoryForm> parentList = this.list(new QueryWrapper<ModelCategoryForm>().lambda()
                .eq(ModelCategoryForm::getParentId, category.getCategoryId()));
        List<ModelCategoryForm> categoryForms = new ArrayList<>();
        if (!CollectionUtils.isEmpty(parentList)) {
            List<Long> childrenIds = parentList.stream().map(ModelCategoryForm::getCategoryId).collect(Collectors.toList());
            categoryForms = this.list(new QueryWrapper<ModelCategoryForm>().lambda().in(ModelCategoryForm::getParentId, childrenIds));
        }
        return modelCategoryFormConvert.sourceToTarget(categoryForms);
    }

    @Override
    public String getEngineClassification(String showClassification, Long libraryId) {
        LambdaQueryWrapper<ModelCategoryForm> wrapper = new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getShowPath, showClassification);
        List<ModelCategoryForm> tmpList = list(wrapper);
        if (CollectionUtil.isEmpty(tmpList)) {
            throw new ServiceException("未找到模型分类");
        }
        return tmpList.get(0).getEnginePath();
    }

    @Override
    public String getShowClassification(String engineClassification, Long libraryId) {
        LambdaQueryWrapper<ModelCategoryForm> wrapper = new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getEnginePath, engineClassification);
        List<ModelCategoryForm> tmpList = list(wrapper);
        if (CollectionUtil.isEmpty(tmpList)) {
            throw new ServiceException("未找到模型分类");
        }
        return tmpList.get(0).getShowPath();
    }

    @Override
    public ModelCategoryForm getClassificationByEngineClassification(String engineClassification, Long libraryId) {
        LambdaQueryWrapper<ModelCategoryForm> wrapper = new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getEnginePath, engineClassification);
        List<ModelCategoryForm> tmpList = list(wrapper);
        if (CollectionUtil.isEmpty(tmpList)) {
            throw new ServiceException("未找到模型分类");
        }
        return tmpList.get(0);
    }

    @Override
    public ModelCategoryForm getClassificationByShowPath(String showPath, Long libraryId) {
        LambdaQueryWrapper<ModelCategoryForm> wrapper = new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getShowPath, showPath);
        List<ModelCategoryForm> tmpList = list(wrapper);
        if (CollectionUtil.isEmpty(tmpList)) {
            throw new ServiceException("未找到模型分类");
        }
        return tmpList.get(0);
    }

    @Override
    public Map<String, String> showToEngineMap(Set<String> showClassificationSet, Long libraryId) {
        Map<String, String> showToEngineClassification = new HashMap<>();
        if (CollectionUtil.isNotEmpty(showClassificationSet)) {
            LambdaQueryWrapper<ModelCategoryForm> wrapper = new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getLibraryId, libraryId)
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                    .in(ModelCategoryForm::getShowPath, showClassificationSet);
            showToEngineClassification.putAll(list(wrapper).stream().collect(Collectors.toMap(ModelCategoryForm::getShowPath, ModelCategoryForm::getEnginePath, (a1, a2) -> a2)));
        }
        return showToEngineClassification;
    }

    @Override
    public Map<String, String> engineToShowMap(Set<String> engineClassificationSet, Long libraryId) {
        Map<String, String> engineToShowClassification = new HashMap<>();
        if (CollectionUtil.isNotEmpty(engineClassificationSet)) {
            LambdaQueryWrapper<ModelCategoryForm> wrapper = new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getLibraryId, libraryId)
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                    .in(ModelCategoryForm::getEnginePath, engineClassificationSet);
            engineToShowClassification.putAll(list(wrapper).stream().collect(Collectors.toMap(ModelCategoryForm::getEnginePath, ModelCategoryForm::getShowPath, (a1, a2) -> a2)));
        }
        return engineToShowClassification;
    }

    @Override
    public Map<String, ModelCategoryForm> engineToShowMapNew2(Set<String> engineClassificationSet, Long libraryId) {
        Map<String, ModelCategoryForm> engineToShowClassification = new HashMap<>();
        if (CollectionUtil.isNotEmpty(engineClassificationSet)) {
            LambdaQueryWrapper<ModelCategoryForm> wrapper = new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getLibraryId, libraryId)
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                    .in(ModelCategoryForm::getEnginePath, engineClassificationSet);
            engineToShowClassification.putAll(list(wrapper).stream().collect(Collectors.toMap(ModelCategoryForm::getEnginePath, a -> a, (a1, a2) -> a2)));
        }
        return engineToShowClassification;
    }

    /**
     * 获取某一个分类的父路径
     *
     * @param one
     * @return java.lang.String
     * @author tangfh
     * @date 2024/4/10 11:00
     */
    private String getBasePath(ModelCategoryForm one) {
        return one.getEnginePath();
    }

    private String getBaseShowPath(ModelCategoryForm one) {
        String basePath = one.getCategoryName();
        if (one.getParentId() != 0) {
            basePath = getBaseShowPathChild(basePath, one);
        }
        return basePath;
    }

    private String getBaseShowPathChild(String basePath, ModelCategoryForm one) {
        ModelCategoryForm two = this.getOne(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getCategoryId, one.getParentId()));
        basePath = two.getCategoryName() + "." + basePath;
        if (two.getParentId() != 0) {
            basePath = getBaseShowPathChild(basePath, two);
        }
        return basePath;
    }

    /**
     * 初始化一个模型库的分类体系
     * 获取默认的分类体系，进行初始化
     *
     * @param libraryId       模型库ID
     * @param libraryUniqueId 模型库唯一标识
     * @param startCommitId   生效commitId
     */
    @Override
    public void initModelCategory(Long libraryId, String libraryUniqueId, Long startCommitId) {
        List<ModelCategoryForm> defaultCategoryList = list(new LambdaQueryWrapper<ModelCategoryForm>()
                .isNull(ModelCategoryForm::getLibraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));
        for (ModelCategoryForm modelCategoryForm : defaultCategoryList) {
            modelCategoryForm.setLibraryId(libraryId);
            modelCategoryForm.setLibraryUniqueId(libraryUniqueId);
            modelCategoryForm.setStartCommitId(startCommitId);
        }
        saveModelCategoryList(defaultCategoryList);
    }

    @Override
    public void saveModelCategoryList(List<ModelCategoryForm> categoryList) {
        Map<Long, List<ModelCategoryForm>> parentIdMap = categoryList.stream().collect(Collectors.groupingBy(ModelCategoryForm::getParentId));
        // 从根节点开始
        List<ModelCategoryForm> categoryFormList = parentIdMap.get(0L);
        saveCategoryListWithParent(categoryFormList, parentIdMap);
    }

    /**
     * @param startCategoryList 顶层分类
     * @param parentIdMap       父节点与子节点的映射
     */
    private void saveCategoryListWithParent(List<ModelCategoryForm> startCategoryList,
                                            Map<Long, List<ModelCategoryForm>> parentIdMap) {
        List<ModelCategoryForm> categoryFormList = startCategoryList;
        while (!categoryFormList.isEmpty()) {
            Map<String, Long> oldIdMap = categoryFormList.stream().collect(Collectors.toMap(ModelCategoryForm::getShowPath, ModelCategoryForm::getCategoryId));

            saveBatch(categoryFormList);
            Map<String, Long> newIdMap = categoryFormList.stream().collect(Collectors.toMap(ModelCategoryForm::getShowPath, ModelCategoryForm::getCategoryId));
            List<ModelCategoryForm> tmpList = new ArrayList<>();
            for (ModelCategoryForm tmp : categoryFormList) {
                List<ModelCategoryForm> categoryFormList1 = parentIdMap.get(oldIdMap.get(tmp.getShowPath()));
                if (CollectionUtil.isNotEmpty(categoryFormList1)) {
                    for (ModelCategoryForm modelCategoryForm : categoryFormList1) {
                        modelCategoryForm.setParentId(newIdMap.get(tmp.getShowPath()));
                    }
                    tmpList.addAll(categoryFormList1);
                }
            }
            categoryFormList = tmpList;
        }
    }

    /**
     * 全部新增
     *
     * @param categoryMap
     * @param libraryId
     * @param libraryUniqueId
     * @param startCommitId
     * @return
     */
    @Override
    public Set<String> saveSystemCategory(Map<String, Object> categoryMap, Long libraryId, String libraryUniqueId, Long startCommitId) {
        if (CollectionUtil.isEmpty(categoryMap)) {
            return Collections.emptySet();
        }
        Set<String> result = new HashSet<>();

        String namePrefix = "装备模型.平台模型";
        List<ModelCategoryForm> list = list(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getShowPath, namePrefix)
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));
        if (CollectionUtil.isEmpty(list)) {
            throw new ServiceException("当前模型库不存在平台分类的基础分类, 请检查");
        }
        long lastCurrentLevel = 1L;
        long lastCurrentCategory = 1L;
        ModelCategoryForm platformBasicCategory = list.get(0);
        Map<String, ModelCategoryForm> lastShowPathMap = new HashMap<>();
        lastShowPathMap.put(platformBasicCategory.getShowPath(), platformBasicCategory);

        // 初始化值
        Map<String, Object> tmpMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : categoryMap.entrySet()) {
            tmpMap.put(namePrefix + "." + entry.getKey(), entry.getValue());
        }

        while (CollectionUtil.isNotEmpty(tmpMap)) {
            Map<String, Object> tmp = new HashMap<>();
            List<ModelCategoryForm> tmpCategoryList = new ArrayList<>();
            for (Map.Entry<String, Object> entry : tmpMap.entrySet()) {
                String absolutePath = entry.getKey();
                String[] split = absolutePath.split("\\.");

                String categoryName = split[split.length - 1];
                String lastCategoryName = absolutePath.substring(0, absolutePath.length() - 1 - categoryName.length());
                ModelCategoryForm lastModelCategoryForm = lastShowPathMap.get(lastCategoryName);

                ModelCategoryForm modelCategoryForm = new ModelCategoryForm();
                modelCategoryForm.setCategoryName(categoryName);
                modelCategoryForm.setCurrentCategory(lastCurrentCategory + 1);
                modelCategoryForm.setCurrentLevel(lastCurrentLevel + 1);
                modelCategoryForm.setShowPath(absolutePath);
                String enginePath = "";
                if (lastCurrentCategory == 1L) {
                    enginePath = lastModelCategoryForm.getEnginePath() + "." + categoryName;
                } else {
                    enginePath = lastModelCategoryForm.getEnginePath();
                }
                modelCategoryForm.setEnginePath(enginePath);
                modelCategoryForm.setParentId(lastModelCategoryForm.getCategoryId());

                modelCategoryForm.setLibraryId(libraryId);
                modelCategoryForm.setLibraryUniqueId(libraryUniqueId);
                modelCategoryForm.setStartCommitId(startCommitId);
                modelCategoryForm.setDescrip("");
                tmpCategoryList.add(modelCategoryForm);

                Object value = entry.getValue();
                if (value instanceof HashMap) {
                    for (Map.Entry<String, Object> nextEntry : ((HashMap<String, Object>) value).entrySet()) {
                        tmp.put(absolutePath + "." + nextEntry.getKey(), nextEntry.getValue());
                    }
                }

                // 截断插入的前缀字符
                result.add(absolutePath.substring(namePrefix.length()));
            }
            saveBatch(tmpCategoryList);
            lastShowPathMap = tmpCategoryList.stream().collect(Collectors.toMap(ModelCategoryForm::getShowPath, it -> it, (a1, a2) -> a2));
            tmpMap = tmp;
            lastCurrentCategory++;
            lastCurrentLevel++;
        }
        return result;
    }

    /**
     * 新增不存在的分类
     *
     * @param categoryMap
     * @param libraryId
     * @param libraryUniqueId
     * @param startCommitId
     * @return
     */
    @Override
    public Set<String> saveSystemCategoryWhenImport(Map<String, Object> categoryMap, Long libraryId, String libraryUniqueId, Long startCommitId) {
        if (CollectionUtil.isEmpty(categoryMap)) {
            return Collections.emptySet();
        }
        Set<String> result = new HashSet<>();

        String namePrefix = "装备模型.平台模型";
        List<ModelCategoryForm> list = list(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getShowPath, namePrefix)
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));
        if (CollectionUtil.isEmpty(list)) {
            throw new ServiceException("当前模型库不存在平台分类的基础分类, 请检查");
        }
        long lastCurrentLevel = 1L;
        long lastCurrentCategory = 1L;
        ModelCategoryForm platformBasicCategory = list.get(0);
        Map<String, ModelCategoryForm> lastShowPathMap = new HashMap<>();
        lastShowPathMap.put(platformBasicCategory.getShowPath(), platformBasicCategory);

        // 初始化值
        Map<String, Object> tmpMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : categoryMap.entrySet()) {
            tmpMap.put(namePrefix + "." + entry.getKey(), entry.getValue());
        }

        while (CollectionUtil.isNotEmpty(tmpMap)) {
            Map<String, Object> tmp = new HashMap<>();
            List<ModelCategoryForm> tmpCategoryList = new ArrayList<>();
            for (Map.Entry<String, Object> entry : tmpMap.entrySet()) {
                String absolutePath = entry.getKey();

                // 判断是否存在
                ModelCategoryForm db = null;
                List<ModelCategoryForm> list1 = list(new LambdaQueryWrapper<ModelCategoryForm>()
                        .eq(ModelCategoryForm::getLibraryId, libraryId)
                        .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                        .eq(ModelCategoryForm::getShowPath, absolutePath));
                if (CollectionUtil.isNotEmpty(list1)) {
                    db = list1.get(0);
                }

                if (Objects.isNull(db)) {
                    String[] split = absolutePath.split("\\.");

                    String categoryName = split[split.length - 1];
                    String lastCategoryName = absolutePath.substring(0, absolutePath.length() - 1 - categoryName.length());
                    ModelCategoryForm lastModelCategoryForm = lastShowPathMap.get(lastCategoryName);
                    ModelCategoryForm modelCategoryForm = new ModelCategoryForm();
                    modelCategoryForm.setCategoryName(categoryName);
                    modelCategoryForm.setCurrentCategory(lastCurrentCategory + 1);
                    modelCategoryForm.setCurrentLevel(lastCurrentLevel + 1);
                    modelCategoryForm.setShowPath(absolutePath);

                    String enginePath;
                    if (lastCurrentCategory == 1L) {
                        enginePath = lastModelCategoryForm.getEnginePath() + "." + categoryName;
                    } else {
                        enginePath = lastModelCategoryForm.getEnginePath();
                    }
                    modelCategoryForm.setEnginePath(enginePath);
                    modelCategoryForm.setParentId(lastModelCategoryForm.getCategoryId());

                    modelCategoryForm.setLibraryId(libraryId);
                    modelCategoryForm.setLibraryUniqueId(libraryUniqueId);
                    modelCategoryForm.setStartCommitId(startCommitId);
                    modelCategoryForm.setDescrip("");
                    save(modelCategoryForm);
                    db = modelCategoryForm;

                    // 截断插入的前缀字符
                    result.add(absolutePath.substring(namePrefix.length()));
                }
                tmpCategoryList.add(db);

                Object value = entry.getValue();
                if (value instanceof HashMap) {
                    for (Map.Entry<String, Object> nextEntry : ((HashMap<String, Object>) value).entrySet()) {
                        tmp.put(absolutePath + "." + nextEntry.getKey(), nextEntry.getValue());
                    }
                }
            }
            lastShowPathMap = tmpCategoryList.stream().collect(Collectors.toMap(ModelCategoryForm::getShowPath, it -> it, (a1, a2) -> a2));
            tmpMap = tmp;
            lastCurrentCategory++;
            lastCurrentLevel++;
        }
        return result;
    }

    @Override
    public ModelCategoryForm findCategory(Long libraryId, String showClassification, String engineClassification, Long currentLevel) {
        LambdaQueryWrapper<ModelCategoryForm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelCategoryForm::getLibraryId, libraryId).eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE);
        if (Objects.nonNull(showClassification)) {
            queryWrapper.eq(ModelCategoryForm::getShowPath, showClassification);
        }
        if (Objects.nonNull(engineClassification)) {
            queryWrapper.eq(ModelCategoryForm::getEnginePath, engineClassification);
        }
        if (Objects.nonNull(currentLevel)) {
            queryWrapper.eq(ModelCategoryForm::getCurrentLevel, currentLevel);
        }
        List<ModelCategoryForm> list = list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            log.warn("未找到对应体系分类, libraryId:{}, showClassification:{}, engineClassification:{}, level:{}", libraryId, showClassification, engineClassification, currentLevel);
            return null;
        }
        return list.get(0);
    }

    /**
     * 添加模型分类
     *
     * @param addForm
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ModelCategoryAddForm addForm) {
        Long parentId = addForm.getParentId();
        String categoryName = addForm.getCategoryName();
        ModelCategoryForm parentCategory = getById(parentId);
        if (Objects.isNull(parentCategory) || parentCategory.getIsDeleted().equals(CommonConstants.TRUE)) {
            throw new ServiceException("父分类不存在");
        }
        // 检查同级中是否存在重复分类
        if (count(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getParentId, parentId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getCategoryName, categoryName)) > 0) {
            throw new ServiceException("同级分类名称重复");
        }

        String libraryUniqueId = parentCategory.getLibraryUniqueId();
        String msg = "添加分类";
        ModelLibraryCommit modelLibraryCommit = modelLibraryService.addCommit(libraryUniqueId, msg);
        Long startCommitId = modelLibraryCommit.getId();

        ModelCategoryForm modelCategoryForm = new ModelCategoryForm();
        modelCategoryForm.setCategoryName(categoryName);
        modelCategoryForm.setParentId(parentId);
        modelCategoryForm.setCurrentLevel(parentCategory.getCurrentLevel() + 1);
        modelCategoryForm.setCurrentCategory(parentCategory.getCurrentCategory() + 1);
        modelCategoryForm.setDescrip("");

        modelCategoryForm.setShowPath(parentCategory.getShowPath() + "." + categoryName);
        String enginePath = Long.valueOf(1L).equals(parentCategory.getCurrentCategory()) ? parentCategory.getEnginePath() + "." + categoryName : parentCategory.getEnginePath();
        modelCategoryForm.setEnginePath(enginePath);

        modelCategoryForm.setStartCommitId(startCommitId);
        modelCategoryForm.setLibraryId(parentCategory.getLibraryId());
        modelCategoryForm.setLibraryUniqueId(parentCategory.getLibraryUniqueId());

        save(modelCategoryForm);
    }

    /**
     * 删除指定的分类ID
     *
     * @param id 分类ID
     */
    @Override
    public void delete(Long id) {
        // 检查该分类下是否存在模型
        ModelCategoryForm categoryForm = getById(id);
        if (Objects.isNull(categoryForm) || categoryForm.getIsDeleted().equals(CommonConstants.TRUE)) {
            throw new ServiceException("父分类不存在");
        }

        int num = paraModuleService.count(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .likeRight(ParaModule::getClassification, categoryForm.getShowPath() + ".")
                .eq(ParaModule::getLibraryId, categoryForm.getLibraryId()));
        num += paraModuleService.count(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .eq(ParaModule::getClassification, categoryForm.getShowPath())
                .eq(ParaModule::getLibraryId, categoryForm.getLibraryId()));
        if (num > 0) {
            throw new ServiceException("当前分类及下属分类关联着平台, 不允许删除");
        }

        Long lastCommitId = modelLibraryService.lastCommitId(categoryForm.getLibraryUniqueId());

        // 删除操作也计入一次commit
        String commitMsg = "删除分类【" + categoryForm.getCategoryName() + "】";
        modelLibraryService.addCommit(categoryForm.getLibraryUniqueId(), commitMsg);

        ModelCategoryForm update = new ModelCategoryForm();
        update.setIsDeleted(CommonConstants.TRUE);
        update.setEndCommitId(lastCommitId);

        update(update, new LambdaQueryWrapper<ModelCategoryForm>().eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getLibraryId, categoryForm.getLibraryId())
                .likeRight(ModelCategoryForm::getShowPath, categoryForm.getShowPath()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Long id, String categoryName) {
        // 检查该分类下是否存在模型
        ModelCategoryForm categoryForm = getById(id);
        if (Objects.isNull(categoryForm) || categoryForm.getIsDeleted().equals(CommonConstants.TRUE)) {
            throw new ServiceException("父分类不存在");
        }

        if (categoryForm.getCategoryName().equals(categoryName)) {
            return;
        }

        Long lastCommitId = modelLibraryService.lastCommitId(categoryForm.getLibraryUniqueId());

        ModelLibraryCommit startCommit = modelLibraryService.addCommit(categoryForm.getLibraryUniqueId(), "修改分类名称");
        Long startCommitId = startCommit.getId();

        String oldShowPath = categoryForm.getShowPath();
        String newShowPath = categoryForm.getShowPath().substring(0, categoryForm.getShowPath().length() - 1 - categoryForm.getCategoryName().length()) + "." + categoryName;

        // 找下属分类
        List<ModelCategoryForm> oldCategoryFormList = list(new LambdaQueryWrapper<ModelCategoryForm>().eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getLibraryId, categoryForm.getLibraryId())
                .likeRight(ModelCategoryForm::getShowPath, oldShowPath + "."));
        // 加上自身
        oldCategoryFormList.add(categoryForm);
        List<ModelCategoryForm> updateCategoryList = oldCategoryFormList.stream().map(a -> {
            ModelCategoryForm update = new ModelCategoryForm();
            String oldShowPathTmp = a.getShowPath();
            if (oldShowPathTmp.equals(oldShowPath)) {
                update.setCategoryName(categoryName);
                update.setShowPath(newShowPath);
            } else {
                // 修改showPath
                String newShowPathTmp = newShowPath + oldShowPathTmp.substring(oldShowPath.length());
                update.setShowPath(newShowPathTmp);
            }
            update.setStartCommitId(startCommitId);
            update.setCategoryId(a.getCategoryId());
            return update;
        }).collect(Collectors.toList());
        updateBatchById(updateCategoryList);

        // 归档历史
        // 这里还有层级概念，需要修正parentId
        Map<Long, List<ModelCategoryForm>> parentIdMap = oldCategoryFormList.stream().collect(Collectors.groupingBy(ModelCategoryForm::getParentId));
        oldCategoryFormList.forEach(artifact -> {
            artifact.setEndCommitId(lastCommitId);
            artifact.setIsDeleted(CommonConstants.TRUE);
        });
        saveCategoryListWithParent(Collections.singletonList(categoryForm), parentIdMap);

        // 修改涉及到的平台的分类信息
        LambdaQueryWrapper<ParaModule> queryWrapper = new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .eq(ParaModule::getLibraryId, categoryForm.getLibraryId())
                .likeRight(ParaModule::getClassification, oldShowPath + ".");
        List<ParaModule> oldList = paraModuleService.list(queryWrapper);
        oldList.addAll(paraModuleService.list(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .eq(ParaModule::getLibraryId, categoryForm.getLibraryId())
                .eq(ParaModule::getClassification, categoryForm.getShowPath())));
        if (CollectionUtil.isEmpty(oldList)) {
            return;
        }

        List<ParaModule> updateList = oldList.stream().map(a -> {
            ParaModule updateModule = new ParaModule();
            String classification = a.getClassification();
            if (classification.equals(oldShowPath)) {
                updateModule.setClassification(newShowPath);
            } else {
                String newClassification = newShowPath + classification.substring(oldShowPath.length());
                updateModule.setClassification(newClassification);
            }
            updateModule.setStartCommitId(startCommitId);
            updateModule.setId(a.getId());
            return updateModule;
        }).collect(Collectors.toList());
        paraModuleService.updateBatchById(updateList);

        oldList.forEach(a -> {
            a.setEndCommitId(lastCommitId);
            a.setIsDeleted(ParaModuleIsDeletedEnum.YES.getCode());
        });
        paraModuleService.saveBatch(oldList);
    }

    @Override
    public void changeVisibility(ModelCategoryVisibilityForm form) {
        Long id = form.getId();
        Integer changedVisibility = form.getVisibility();
        ModelCategoryForm categoryForm = getById(id);
        if (Objects.isNull(categoryForm) || categoryForm.getIsDeleted().equals(CommonConstants.TRUE)) {
            throw new ServiceException("父分类不存在");
        }

        if (categoryForm.getVisibility().equals(changedVisibility)) {
            return;
        }

        Long lastCommitId = modelLibraryService.lastCommitId(categoryForm.getLibraryUniqueId());
        ModelLibraryCommit startCommit = modelLibraryService.addCommit(categoryForm.getLibraryUniqueId(), "修改分类可见性");
        Long startCommitId = startCommit.getId();

        ModelCategoryForm update = new ModelCategoryForm();
        update.setVisibility(changedVisibility);
        update.setStartCommitId(startCommitId);
        update.setCategoryId(categoryForm.getCategoryId());
        updateById(update);

        // 归档旧分类
        categoryForm.setCategoryId(null);
        categoryForm.setEndCommitId(lastCommitId);
        categoryForm.setIsDeleted(CommonConstants.TRUE);
        save(categoryForm);

    }

    @Override
    public List<ModelCategoryFormTreeVo> modelTreeCountry(ModelTreeForm modelTreeForm) {
        //1.查询topId模型
        ModelCategoryForm categoryFormTop = this.getOne(new QueryWrapper<ModelCategoryForm>().lambda()
                .eq(ModelCategoryForm::getCategoryId, modelTreeForm.getTopId())
                .eq(ModelCategoryForm::getLibraryId, modelTreeForm.getLibraryId())
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));

        //2.处理分类树
        List<ModelCategoryFormTreeVo> modelCategoryFormTree = getModelCategoryFormTreeNew(modelTreeForm, categoryFormTop, true);
        if (modelCategoryFormTree == null) return null;
        //3.拼接模型分类下面的实例模型
        List<ModelCategoryFormTreeVo> result = new ArrayList<>();
        for (ModelCategoryFormTreeVo modelCategoryFormTreeVo : modelCategoryFormTree) {
            List<ModelCategoryFormTreeVo> modelCategoryFormTreeNew = handleParaModuleToTreeNew(
                    modelTreeForm,
                    categoryFormTop,
                    modelCategoryFormTreeVo.getChildren(),
                    modelTreeForm.getTopId(),
                    modelCategoryFormTreeVo.getName()
            );
            ModelCategoryFormTreeVo modelCategoryFormTreeVo1 = new ModelCategoryFormTreeVo();
            modelCategoryFormTreeVo1.setName(modelCategoryFormTreeVo.getName());
            modelCategoryFormTreeVo1.setChildren(new ArrayList<>(modelCategoryFormTreeNew));
            result.add(modelCategoryFormTreeVo1);
        }
        result.sort(Comparator.comparing(r -> "其他".equals(r.getName()) ? "\uFFFF" + r.getName() : r.getName()));
        List<ModelCategoryFormTreeVo> selectList;
        if (StringUtils.isNoneBlank(modelTreeForm.getCountrySelect())) {
            selectList = result.stream().filter(obj -> modelTreeForm.getCountrySelect().equals(obj.getName())).collect(Collectors.toList());
        } else {
            selectList = result;
        }
        if (StringUtils.isBlank(modelTreeForm.getPlatformSelect())) {
            return selectList;
        } else {
            //4.内存处理搜索框模糊搜索
            List<ModelCategoryFormTreeVo> tree = new ArrayList<>();
            if (!CollectionUtils.isEmpty(selectList)) {
                for (ModelCategoryFormTreeVo categoryFormTreeVo : selectList) {
                    ModelCategoryFormTreeVo matchingNodes = findMatchingNodes(categoryFormTreeVo, modelTreeForm.getPlatformSelect());
                    if (Objects.nonNull(matchingNodes)) {
                        tree.add(matchingNodes);
                    }
                }

            }
            return tree;
        }
    }

    /**
     * 处理分类树[1查询数据库符合条件的集合 2构建分类树 ]
     *
     * @param modelTreeForm
     * @return
     */
    private List<ModelCategoryFormTreeVo> getModelCategoryFormTreeNew(ModelTreeForm modelTreeForm, ModelCategoryForm categoryFormTop, Boolean isNeedIcon) {
        // 1查询数据库符合条件的集合
        //设置分类过滤条件:传为空数组时则不过滤,传空对象时设置默认过滤值,传其他数组则过滤数组
        boolean filterListFlag = true;
        if (CollectionUtils.isEmpty(modelTreeForm.getFilterList())) {
            if (Objects.nonNull(modelTreeForm.getFilterList()) && modelTreeForm.getFilterList().size() == 0) {
                filterListFlag = false;
            } else {
                modelTreeForm.setFilterList(Collections.singletonList(ModelCategoryEnum.WEAPON_MODEL.getMsg()));
            }
        }

        // 查询模型库的分类
        LambdaQueryWrapper<ModelCategoryForm> queryWrapper = new QueryWrapper<ModelCategoryForm>().lambda()
                .notIn(filterListFlag, ModelCategoryForm::getCategoryName, modelTreeForm.getFilterList())
                .eq(ModelCategoryForm::getLibraryId, modelTreeForm.getLibraryId())
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE);
        if (modelTreeForm.isFilterVisible()) {
            queryWrapper.eq(ModelCategoryForm::getVisibility, CommonConstants.TRUE);
        }
        List<ModelCategoryForm> moduleCategoryFormList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(moduleCategoryFormList)) return null;

        //2 构建分类树
        //映射树模型集合
        List<ModelCategoryFormTreeVo> modelCategoryFormList = moduleCategoryFormList.stream().map(modelCategory -> {
            ModelCategoryFormTreeVo node = new ModelCategoryFormTreeVo();
            node.setId(modelCategory.getCategoryId());
            node.setParentId(modelCategory.getParentId());
            node.setName(modelCategory.getCategoryName());

            if (isNeedIcon) {
                if (Objects.nonNull(HexUtil.decodeHex(modelCategory.getIcon()))) {
                    node.setIcon(new String(HexUtil.decodeHex(modelCategory.getIcon())));
                }
            }
            node.setIsLastNode(false);
            node.setCurrentCategory(modelCategory.getCurrentCategory());
            node.setType(modelCategory.getType());
            node.setPath(modelCategory.getEnginePath());
            node.setVisibility(modelCategory.getVisibility());
            node.setLabel(modelCategory.getLabel());
            return node;
        }).collect(Collectors.toList());

        ArrayList<ModelCategoryFormTreeVo> trees = new ArrayList<>();
        //处理父级路径
        String baseName = "";
        if (Objects.nonNull(categoryFormTop)) {
            baseName = categoryFormTop.getCategoryName() + ".";
        }

        List<ModelCategoryFormTreeVo> resultList = new ArrayList<>();


        List<ParaModule> paraModules = paraModuleMapper.selectList(new LambdaQueryWrapper<>());
        List<String> states = paraModules.stream().map(ParaModule::getState).distinct().filter(x -> !org.apache.commons.lang.StringUtils.isEmpty(x)).collect(Collectors.toList());

        //递归查找子集
        for (ModelCategoryFormTreeVo treeNode : modelCategoryFormList) {
            if (!String.valueOf(modelTreeForm.getTopId()).equals(String.valueOf(treeNode.getParentId()))) {
                continue;
            }
            // 根节点
            treeNode.setParentPath(baseName + treeNode.getName());
            if (containFilterItemNew(treeNode.getPath())) {
                continue;
            }
            trees.add(findChildrenNew(treeNode, modelCategoryFormList));
        }
        trees.sort(ModelCategoryConstant.comparator);
        for (String state : states) {
            ModelCategoryFormTreeVo modelCategoryFormTreeVo = new ModelCategoryFormTreeVo();
            modelCategoryFormTreeVo.setChildren(trees);
            boolean flag = state.equals("未定义");
            modelCategoryFormTreeVo.setName(flag ? "其他" : state);
            resultList.add(modelCategoryFormTreeVo);
        }
        return resultList.stream().distinct().sorted(ModelCategoryConstant.comparator).collect(Collectors.toList());
    }

    private static boolean containFilterItemNew(String parentPath) {
        // 平台排除武器平台下的分类
        // 组件排除其他组件.天线模式
        if (StringUtils.isEmpty(parentPath)) {
            return false;
        }
        return parentPath.contains("其他组件.天线模式");
    }

    /**
     * 分类递归查找分类树子节点
     *
     * @param treeNodes
     * @return
     */
    private static ModelCategoryFormTreeVo findChildrenNew(ModelCategoryFormTreeVo treeNode, List<ModelCategoryFormTreeVo> treeNodes) {
        for (ModelCategoryFormTreeVo it : treeNodes) {
            if (!String.valueOf(treeNode.getId()).equals(String.valueOf(it.getParentId()))) {
                continue;
            }
            if (treeNode.getChildren() == null) {
                treeNode.setChildren(new ArrayList<>());
            }
            it.setParentPath(treeNode.getParentPath() + "." + it.getName());
            if (containFilterItem(it.getPath())) {
                continue;
            }
            treeNode.add(findChildrenNew(it, treeNodes));
        }
        // 这里获取到treeNode的children
        ArrayList<ModelCategoryFormTreeVo> children = treeNode.getChildren();
        if (CollectionUtil.isNotEmpty(children)) {
            treeNode.getChildren().sort(ModelCategoryConstant.comparator);
        }
        return treeNode;
    }

    /**
     * 拼接模型分类下面的实例模型[1 查询符合条件的模型 2拼接模型子节点]
     *
     * @author madan
     * @date 2023/3/22 18:51
     */
    private List<ModelCategoryFormTreeVo> handleParaModuleToTreeNew(ModelTreeForm modelTreeForm, ModelCategoryForm categoryForm,
                                                                    List<ModelCategoryFormTreeVo> modelCategoryFormTreeVos,
                                                                    Long topId, String state) {
        // 查询符合条件的模型
        // 模型列表根据名称进行排序
        List<ParaModule> paraModuleList = paraModuleMapper.selectSimpleList(modelTreeForm.getSideSelect(), modelTreeForm.getLibraryId());
        // 过滤 武器平台、其他组件.天线模式
        paraModuleList = paraModuleList.stream().filter(module -> !StringUtils.isBlank(module.getClassification())).collect(Collectors.toList());

        //2拼接模型子节点
        //映射树模型集合
        List<ModelCategoryFormTreeVo> paraNodeVos = new ArrayList<>();
        for (ParaModule paraModule : paraModuleList) {
            if (!StringUtils.isEmpty(paraModule.getState())) {
                if (state.equals(paraModule.getState())) {
                    ModelCategoryFormTreeVo nodeVo = new ModelCategoryFormTreeVo();

                    nodeVo.setParentPath(paraModule.getClassification());

                    nodeVo.setName(paraModule.getModule());
                    nodeVo.setId(paraModule.getId());
                    if (Objects.nonNull(HexUtil.decodeHex(paraModule.getIcon()))) {
                        nodeVo.setIcon(new String(Base64.getEncoder().encode(HexUtil.decodeHex(paraModule.getIcon()))));
                    }
                    nodeVo.setState(paraModule.getState());
                    nodeVo.setImage(paraModule.getImage());
                    nodeVo.setSide(paraModule.getSide());
                    nodeVo.setIsLastNode(true);
                    nodeVo.setDescribed(paraModule.getDescribed());
                    nodeVo.setCreatedBy(paraModule.getCreatedBy());
                    nodeVo.setCreatedTime(paraModule.getCreatedTime());
                    nodeVo.setType(paraModule.getType());
                    paraNodeVos.add(nodeVo);
                } else if (state.equals("其他")) {
                    if (paraModule.getState().equals("未定义") || paraModule.getState().isEmpty()) {
                        ModelCategoryFormTreeVo nodeVo = new ModelCategoryFormTreeVo();

                        nodeVo.setParentPath(paraModule.getClassification());

                        nodeVo.setName(paraModule.getModule());
                        nodeVo.setId(paraModule.getId());
                        if (Objects.nonNull(HexUtil.decodeHex(paraModule.getIcon()))) {
                            nodeVo.setIcon(new String(Base64.getEncoder().encode(HexUtil.decodeHex(paraModule.getIcon()))));
                        }
                        nodeVo.setState(paraModule.getState());
                        nodeVo.setImage(paraModule.getImage());
                        nodeVo.setSide(paraModule.getSide());
                        nodeVo.setIsLastNode(true);
                        nodeVo.setDescribed(paraModule.getDescribed());
                        nodeVo.setCreatedBy(paraModule.getCreatedBy());
                        nodeVo.setCreatedTime(paraModule.getCreatedTime());
                        nodeVo.setType(paraModule.getType());
                        paraNodeVos.add(nodeVo);
                    }
                }
            }
        }
        //处理base路径,顶级父路径默认为空字符串,不是顶级时,把父级路径加上
        String basePath = "";
        if (Objects.nonNull(categoryForm) && categoryForm.getParentId() != 0) {
            ModelCategoryForm one = this.getOne(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getCategoryId, categoryForm.getParentId()));
            basePath = getBaseShowPath(one);
        }
        basePath = StringUtils.isBlank(basePath) ? basePath : basePath + ".";
        //通过parentPath拼接分类树的最后一个模型节点
        return this.handleParaModuleNew(modelCategoryFormTreeVos, paraNodeVos, basePath, topId);
    }

    /**
     * 通过parentPath拼接分类树的最后一个模型节点
     *
     * @author madan
     * @date 2023/3/22 18:51
     */
    private ArrayList<ModelCategoryFormTreeVo> handleParaModuleNew(List<ModelCategoryFormTreeVo> modelCategoryFormTreeVos,
                                                                   List<ModelCategoryFormTreeVo> paraNodeVos,
                                                                   String parentPath,
                                                                   Long topId) {

        ArrayList<ModelCategoryFormTreeVo> filteredList = new ArrayList<>();

        List<ModelCategoryFormTreeVo> trees = new ArrayList<>();
        for (ModelCategoryFormTreeVo modelCategoryFormTreeVo : modelCategoryFormTreeVos) {
            ModelCategoryFormTreeVo modelCategoryFormTreeVo1 = new ModelCategoryFormTreeVo();
            BeanUtil.copyProperties(modelCategoryFormTreeVo, modelCategoryFormTreeVo1);
            trees.add(modelCategoryFormTreeVo1);
        }

        for (ModelCategoryFormTreeVo categoryFormTreeVo : trees) {
            ArrayList<ModelCategoryFormTreeVo> children = categoryFormTreeVo.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                categoryFormTreeVo.setChildren(children);
            }
            ArrayList<ModelCategoryFormTreeVo> tmpChildren = this.handleParaModuleNew(categoryFormTreeVo.getChildren(), paraNodeVos, parentPath, topId);

            // 添加模型列表
            ArrayList<ModelCategoryFormTreeVo> currentModelList = new ArrayList<>();
            for (ModelCategoryFormTreeVo paraNodeVo : paraNodeVos) {
                String showPath = parentPath + categoryFormTreeVo.getParentPath();
                String tmpShowPath = paraNodeVo.getParentPath();
                if (showPath.equals(tmpShowPath)) {
                    paraNodeVo.setPath(categoryFormTreeVo.getPath());
                    currentModelList.add(paraNodeVo);
                }
            }
            tmpChildren.addAll(currentModelList);

            // 平台列表, 如果当前节点下没有任何子节点, 则不将该节点展示出来
            if (Long.valueOf(ModelCategoryEnum.MODEL.getCode()).equals(topId) && CollectionUtil.isEmpty(tmpChildren)) {
                continue;
            }
            categoryFormTreeVo.setChildren(tmpChildren);
            filteredList.add(categoryFormTreeVo);
        }

        return filteredList;
    }
}
