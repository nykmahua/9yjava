package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.base.enums.PlatformTypeCategoryEnum;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateFromTplRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.*;
import com.vire.code.scenario.module.entity.vo.core.PlatformComponentInfoVO;
import com.vire.code.scenario.module.entity.vo.core.PlatformTypeInfoVO;
import com.vire.code.scenario.module.entity.vo.core.PlatformTypeVO;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.*;
import com.vire.code.scenario.module.utils.script.ScriptUtil;
import com.vire.code.scenario.scenario.utils.CollUtils;
import com.vire.code.scenario.scenario.utils.StrUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlatTypeServiceImpl extends ServiceImpl<PlatTypeMapper, PlatType>
        implements IPlatTypeService {

    private final PlatParamMapper platParamMapper;

    private final PlatComponentMapper platComponentMapper;

    private final PlatComponentParamMapper platComponentParamMapper;

    private final PlatCategoryMapper platCategoryMapper;

    private final ITemplateParamService templateParamService;

    private final IPlatComponentService platComponentService;

    private final IResourceService resourceService;

    private final IPlatParamService platParamService;

    private final IPlatCategoryService platCategoryService;

    private final IModelService modelService;

    private final IModelParamService modelParamService;

    private final IModelTypeService modelTypeService;

    public PlatTypeServiceImpl(PlatParamMapper platParamMapper,
                               PlatComponentMapper platComponentMapper,
                               PlatComponentParamMapper platComponentParamMapper,
                               PlatCategoryMapper platCategoryMapper, ITemplateParamService templateParamService,
                               IPlatComponentService platComponentService, IResourceService resourceService, IPlatParamService platParamService, IPlatCategoryService platCategoryService, IModelService modelService, IModelParamService modelParamService, IModelTypeService modelTypeService) {
        this.platParamMapper = platParamMapper;
        this.platComponentMapper = platComponentMapper;
        this.platComponentParamMapper = platComponentParamMapper;
        this.platCategoryMapper = platCategoryMapper;
        this.templateParamService = templateParamService;
        this.platComponentService = platComponentService;
        this.resourceService = resourceService;
        this.platParamService = platParamService;
        this.platCategoryService = platCategoryService;
        this.modelService = modelService;
        this.modelParamService = modelParamService;
        this.modelTypeService = modelTypeService;
    }

    @Override
    public List<PlatTypeVo> getList(String categoryLevel1, String categoryLevel2, String keyword) {
        LambdaQueryWrapper<PlatType> query = Wrappers.<PlatType>lambdaQuery().eq(PlatType::getTemplateType, true);
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(PlatType::getName, keyword);
        }
        if (StringUtils.isNotBlank(categoryLevel1)) {
            query = query.eq(PlatType::getCategoryLevel1, categoryLevel1);
        }
        if (StringUtils.isNotBlank(categoryLevel2)) {
            query = query.eq(PlatType::getCategoryLevel2, categoryLevel2);
        }

        List<PlatTypeVo> platTypes = baseMapper.selectList(query).stream().map(e -> {
            PlatTypeVo vo = new PlatTypeVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return platTypes;
    }

    @Override
    public List<String> getAllSides() {
        QueryWrapper<PlatType> query = Wrappers.<PlatType>query().select("DISTINCT side")
                .isNotNull("side").ne("side", "");
        List<PlatType> platTypes = baseMapper.selectList(query);
        List<String> sides = new ArrayList<>();
        for (PlatType platType : platTypes) {
            sides.add(platType.getSide());
        }
        return sides;
    }

    @Override
    public List<PlatTypeTreeVo> getTree(String side, String keyword) {
        Map<Long, List<PlatTypeTreeVo>> platformTypes = getPlatformTypes(side, keyword);
        List<PlatTypeTreeVo> categoryTree = getCategoryTree();

        TreeBuilder.walk(categoryTree, node -> {
            if (node.getType() != PlatTypeTreeVo.Type.CATEGORY) {
                return;
            }
            List<PlatTypeTreeVo> platTypes = platformTypes.get(node.getId());
            if (node.getChildren() == null) {
                node.setChildren(platTypes);
            }
        });

        return categoryTree;
    }

    private Map<Long, List<PlatTypeTreeVo>> getPlatformTypes(String side, String keyword) {
        LambdaQueryWrapper<PlatType> query = Wrappers.<PlatType>lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(PlatType::getName, keyword);
        }
        if (StringUtils.isNotBlank(side)) {
            query = query.like(PlatType::getSide, side);
        }
        List<PlatTypeVo> platformTypes = baseMapper.selectList(query).stream().map(e -> {
            PlatTypeVo vo = new PlatTypeVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());

        Map<Long, List<PlatTypeTreeVo>> pMap = new HashMap<>();
        for (PlatTypeVo p : platformTypes) {
            PlatTypeTreeVo tPlat = new PlatTypeTreeVo();
            tPlat.setId(p.getId());
            tPlat.setName(p.getName());
            tPlat.setState(p.getState());
            tPlat.setSide(p.getSide());
            tPlat.setType(PlatTypeTreeVo.Type.PLATFORM_TYPE);
            tPlat.setParentId(p.getParentId());
            tPlat.setUniqueId(PlatTypeTreeVo.Type.PLATFORM_TYPE + "_" + p.getId());

            Long categoryId = p.getCategoryId();
            if (categoryId == null) {
                categoryId = -1L;
            }

            List<PlatTypeTreeVo> pList = pMap.getOrDefault(categoryId, new ArrayList<>());
            pList.add(tPlat);
            pMap.put(categoryId, pList);
        }

        return pMap;
    }

    private List<PlatTypeTreeVo> getCategoryTree() {
        LambdaQueryWrapper<PlatCategory> query = Wrappers.lambdaQuery();
        List<PlatCategory> categories = platCategoryMapper.selectList(query);

        Long platCategoryId = null;
        for (PlatCategory category : categories) {
            if ("平台模型".equals(category.getName())) {
                platCategoryId = category.getId();
            }
        }

        List<PlatTypeTreeVo> tCategories = new ArrayList<>();
        PlatTypeTreeVo unclassifiedNode = new PlatTypeTreeVo();
        unclassifiedNode.setId(-1L);
        unclassifiedNode.setName("未分类");
        unclassifiedNode.setType(PlatTypeTreeVo.Type.CATEGORY);
        unclassifiedNode.setUniqueId(PlatTypeTreeVo.Type.CATEGORY + "_-1");
        unclassifiedNode.setParentId(platCategoryId);
        tCategories.add(unclassifiedNode);

        for (PlatCategory category : categories) {
            if (!category.isVisible()) {
                continue;
            }

            PlatTypeTreeVo tCategory = new PlatTypeTreeVo();
            tCategory.setId(category.getId());
            tCategory.setType(PlatTypeTreeVo.Type.CATEGORY);
            tCategory.setName(category.getName());
            tCategory.setIcon(category.getIcon());
            tCategory.setParentId(category.getParentId());
            tCategory.setUniqueId(PlatTypeTreeVo.Type.CATEGORY + "_" + category.getId());
            tCategories.add(tCategory);
        }

        List<PlatTypeTreeVo> tree = TreeBuilder.build(tCategories);
        if (!categories.isEmpty()) {
            return tree.get(0).getChildren();
        }

        return tCategories;
    }

    @Override
    public PlatTypeVo get(Long id, boolean withTemplate) {
        PlatType platType = baseMapper.selectById(id);
        PlatTypeVo platTypeVo = new PlatTypeVo();
        BeanUtils.copyProperties(platType, platTypeVo);

        Long model3dId = platTypeVo.getModel3d();
        if (model3dId != null) {
            Resource resource = resourceService.getById(model3dId);
            platTypeVo.setModel3dName(resource.getName());
            platTypeVo.setModel3dFile(resource.getFileId());
        }

        if (!withTemplate) {
            platTypeVo.setTemplate(null);
        }

        List<PlatComponentVo> components = platComponentService.getList(id, null);
        List<PlatParamVo> params = getPlatParams(id);
        platTypeVo.setComponents(components);
        platTypeVo.setParams(params);
        return platTypeVo;
    }

    @Override
    public Long getIdByName(String name) {
        PlatType platType = baseMapper.selectOne(Wrappers.<PlatType>lambdaQuery()
                .select(PlatType::getId).eq(PlatType::getName, name)
        );
        if (platType != null) {
            return platType.getId();
        }
        return null;
    }

    public List<PlatParamVo> getPlatParams(Long platTypeId) {
        LambdaQueryWrapper<PlatParam> query = Wrappers.<PlatParam>lambdaQuery().eq(PlatParam::getPlatTypeId, platTypeId);
        List<PlatParamVo> platParams = platParamMapper.selectList(query).stream().map(e -> {
            PlatParamVo vo = new PlatParamVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return platParams;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public long create(PlatTypeCreateRequest request) {
        PlatType platType = new PlatType();
        BeanUtils.copyProperties(request, platType);
        platType.setTemplateType(true);
        baseMapper.insert(platType);
        createParams(request.getTemplate(), platType.getId());
        return platType.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public long createFromTemplate(PlatTypeCreateFromTplRequest request) {
        return copy(request.getTemplateId(), request.getCategoryId(), request.getName());
    }

    private void createParams(String template, long platTypeId) {
        if (StringUtils.isBlank(template)) {
            return;
        }

        List<PlatParam> params = platParamMapper.selectList(Wrappers.<PlatParam>lambdaQuery()
                .select(PlatParam::getName)
                .eq(PlatParam::getPlatTypeId, platTypeId
                )
        );

        Map<String, Boolean> paramMap = new HashMap<>();
        for (PlatParam param : params) {
            paramMap.put(param.getName(), true);
        }

        Map<String, TemplateParamVo> templateParams = templateParamService.getMap("WSF_PLATFORM");

        ScriptUtil.extractParams(template).stream().map(scriptParam -> {
            String name = scriptParam.getName();
            String defaultValue = scriptParam.getDefaultValue();
            String defaultUnit = scriptParam.getDefaultUnit();
            List<String> candidateUnits = null;
            List<String> candidateValues = null;
            String displayName = null;
            String valueType = null;

            TemplateParamVo templateParam = templateParams.get(name);
            if (templateParam != null) {
                displayName = templateParam.getDisplayName();
                candidateUnits = templateParam.getCandidateUnits();
                candidateValues = templateParam.getCandidateValues();
                if (defaultValue == null) {
                    defaultValue = templateParam.getDefaultValue();
                }
                if (defaultUnit == null) {
                    defaultUnit = templateParam.getDefaultValueUnit();
                }
                valueType = templateParam.getValueType();
            }

            if (!paramMap.containsKey(name)) {
                PlatParam p = new PlatParam();
                p.setName(name);
                p.setDisplayName(displayName);
                p.setValueType(valueType);
                p.setDefaultValue(defaultValue);
                p.setValue(defaultValue);
                p.setCandidateValues(candidateValues);
                p.setUnit(defaultUnit);
                p.setCandidateUnits(candidateUnits);
                p.setPlatTypeId(platTypeId);
                return p;
            }
            return null;
        }).filter(Objects::nonNull).forEach(p -> platParamMapper.insert(p));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void modify(Long id, PlatTypeModifyRequest request) {
        PlatType platType = baseMapper.selectById(id);
        if (platType == null) {
            throw new ServiceException("平台类型不存在");
        }

        PlatType newPlatType = new PlatType();
        BeanUtils.copyProperties(request, newPlatType);
        newPlatType.setId(id);

        baseMapper.updateById(newPlatType);

        createParams(request.getTemplate(), platType.getId());
    }

    private long copy(Long id, Long categoryId, String name) {
        PlatTypeVo originPlatType = get(id, true);

        PlatType platType = new PlatType();
        BeanUtils.copyProperties(originPlatType, platType);
        platType.setId(null);
        platType.setName(name);
        platType.setCategoryId(categoryId);
        platType.setTemplateId(id);
        platType.setTemplateType(false);
        baseMapper.insert(platType);
        Long newPlatTypeId = platType.getId();

        List<PlatParamVo> params = originPlatType.getParams();
        if (params != null) {
            for (PlatParamVo param : params) {
                PlatParam newParam = new PlatParam();
                BeanUtils.copyProperties(param, newParam);
                newParam.setId(null);
                newParam.setPlatTypeId(newPlatTypeId);
                platParamMapper.insert(newParam);
            }
        }

        List<PlatComponentVo> components = originPlatType.getComponents();
        if (components != null) {
            for (PlatComponentVo component : components) {
                PlatComponent platComponent = new PlatComponent();
                BeanUtils.copyProperties(component, platComponent);
                platComponent.setId(null);
                platComponent.setPlatTypeId(newPlatTypeId);
                platComponentMapper.insert(platComponent);
                long newPlatComponentId = platComponent.getId();

                List<PlatComponentParamVo> cParams = component.getParams();
                if (cParams != null) {
                    for (PlatComponentParamVo param : cParams) {
                        PlatComponentParam newParam = new PlatComponentParam();
                        BeanUtils.copyProperties(param, newParam);
                        newParam.setId(null);
                        newParam.setComponentId(newPlatComponentId);
                        platComponentParamMapper.insert(newParam);
                    }
                }
            }
        }

        return newPlatTypeId;
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public List<PlatformTypeVO> getPlatformTypeList(String name) {
        LambdaQueryWrapper<PlatType> queryWrapper = Wrappers.lambdaQuery(PlatType.class)
                .like(StrUtils.isNotBlank(name), PlatType::getName, name)
                .eq(PlatType::getTemplateType, 0);
        List<PlatType> platTypeList = list(queryWrapper);
        if (CollUtils.isEmpty(platTypeList)) {
            return Collections.emptyList();
        }
        return buildPlatformTypeVO(platTypeList);
    }

    private List<PlatformTypeVO> buildPlatformTypeVO(List<PlatType> platTypeList) {
        if (CollUtils.isEmpty(platTypeList)) {
            return Collections.emptyList();
        }
        List<Long> categoryIdList = CollUtils.mapToList(platTypeList, PlatType::getCategoryId);
        Map<Long,PlatCategory> platCategoryMap = platCategoryService.selectMapByIds(categoryIdList);

        List<PlatformTypeVO> result = new ArrayList<>();
        PlatformTypeVO platformTypeVO;
        for (PlatType platType : platTypeList) {
            platformTypeVO = BeanUtil.toBean(platType,PlatformTypeVO.class);
            result.add(platformTypeVO);
            if (platCategoryMap.containsKey(platType.getCategoryId())) {
                PlatCategory platCategory = platCategoryMap.get(platType.getCategoryId());
                String icon = platCategory.getIcon();
                platformTypeVO.setCategoryName(PlatformTypeCategoryEnum.getCategoryName(icon));
            }
        }
        return result;
    }

    @Override
    public PlatformTypeInfoVO getPlatformTypeInfo(Long id) {
        PlatType platType = validateExist(id);
        Resource resource = resourceService.getById(platType.getModel3d());
        // 1.查询平台类型参数
        List<PlatParam> platParamList = platParamService.selectListByPlatTypeId(id);
        // 2.获取平台类型组件
        List<PlatformComponentInfoVO> platformComponentInfoList = platComponentService.selectListByPlatTypeId(id);
        return buildPlatformTypeInfoVO(platType,resource,platParamList,platformComponentInfoList);
    }

    @Override
    public ModelVO getModelAll() {
        LambdaQueryWrapper<PlatType> queryWrapper = Wrappers.lambdaQuery(PlatType.class)
                .eq(PlatType::getTemplateType, 0);
        List<PlatType> platTypeList = list(queryWrapper);

        LambdaQueryWrapper<Model> wrapper = Wrappers.lambdaQuery(Model.class)
                .eq(Model::getTemplateType, 0);
        List<Model> modelList = modelService.list(wrapper);
        List<Long> modelIdList = CollUtils.mapToList(modelList, Model::getId);
        List<Long> typeIdList = CollUtils.mapToList(modelList, Model::getTypeId);
        Map<Long,List<ModelParam>> modelParamMap = modelParamService.selectMapByModelId(modelIdList);
        List<ModelType> modelTypes = modelTypeService.listByIds(typeIdList);
        Map<Long, ModelType> modelTypeMap = CollUtils.listToMap(modelTypes, ModelType::getId);

        List<Long> platformTypeIdList = CollUtils.mapToList(platTypeList, PlatType::getId);
        // 平台参数 Map
        Map<Long, List<PlatParam>> platformParamMap = platParamService.selectMapByPlatTypeId(platformTypeIdList);
        Map<Long,List<PlatformComponentInfoVO>> componentMap = platComponentService.selectMapByPlatTypeId(platformTypeIdList);
        return buildModelVO(platTypeList,modelList,modelParamMap,platformParamMap,modelTypeMap,componentMap);
    }

    private ModelVO buildModelVO(List<PlatType> platTypeList, List<Model> modelList,Map<Long,List<ModelParam>> modelParamMap,Map<Long, List<PlatParam>> platformParamMap,Map<Long, ModelType> modelTypeMap,Map<Long,List<PlatformComponentInfoVO>> componentMap) {
        ModelVO modelVO = new ModelVO();
        List<ModelVO.PlatformType> platformTypeList = new ArrayList<>();
        List<ModelVO.PlatformTypeComponent> platformTypeComponentList = new ArrayList<>();
        modelVO.setPlatformTypeList(platformTypeList);
        modelVO.setComponentList(platformTypeComponentList);

        ModelVO.PlatformType platformType;
        ModelVO.PlatformTypeComponent component;
        for (PlatType platType : platTypeList) {
            platformType = new ModelVO.PlatformType();
            platformTypeList.add(platformType);
            platformType.setName(platType.getName());

            String type = getType(platType.getParentId());
            platformType.setType(type);
            platformType.setTemplate(platType.getTemplate());

            if (platformParamMap.containsKey(platType.getId())) {
                List<PlatParam> platParamList = platformParamMap.get(platType.getId());
                Map<String,String> params = new HashMap<>();
                for (PlatParam platParam : platParamList) {
                    String value = platParam.getValue();
                    String unit = platParam.getUnit();
                    if (StrUtils.isNotBlank(unit)) {
                        value = value + " " + unit;
                    }
                    params.put(platParam.getName(),value);
                }
                platformType.setParams(params);
            }

            if (!componentMap.containsKey(platType.getId())) {
                continue;
            }
            List<PlatformComponentInfoVO> componentInfoVOList = componentMap.get(platType.getId());
            List<ModelVO.PlatformTypeComponent> componentList = new ArrayList<>();
            platformType.setComponents(componentList);
            for (PlatformComponentInfoVO platformComponentInfoVO : componentInfoVOList) {
                component = new ModelVO.PlatformTypeComponent();
                componentList.add(component);
                component.setName(platformComponentInfoVO.getName());
                component.setType(platformComponentInfoVO.getType());
                component.setTemplate(platformComponentInfoVO.getTemplate());

                List<PlatComponentParam> platComponentParamList = platformComponentInfoVO.getPlatComponentParamList();
                Map<String,String> params = new HashMap<>();
                for (PlatComponentParam platComponentParam : platComponentParamList) {
                    String value = platComponentParam.getValue();
                    String unit = platComponentParam.getUnit();
                    if (StrUtils.isNotBlank(unit)) {
                        value = value + " " + unit;
                    }
                    params.put(platComponentParam.getName(),value);
                }
                component.setParams(params);
            }
        }

        for (Model model : modelList) {
            component = new ModelVO.PlatformTypeComponent();
            platformTypeComponentList.add(component);
            component.setName(model.getName());
            component.setType(model.getType());
            component.setTemplate(model.getTemplate());

            if (modelTypeMap.containsKey(model.getTypeId())) {
                ModelType modelType = modelTypeMap.get(model.getTypeId());
                component.setComponentType(modelType.getName());
            }
            if (!modelParamMap.containsKey(model.getId())) {
                continue;
            }
            List<ModelParam> modelParamList = modelParamMap.get(model.getId());
            Map<String,String> params = new HashMap<>();
            component.setParams(params);
            for (ModelParam modelParam : modelParamList) {
                String value = modelParam.getValue();
                String unit = modelParam.getUnit();
                if (StrUtils.isNotBlank(unit)) {
                    value = value + " " + unit;
                }
                params.put(modelParam.getName(),value);
            }

        }
        return null;
    }

    private String getType(Long parentId) {
        return null;
    }

    private PlatformTypeInfoVO buildPlatformTypeInfoVO(PlatType platType,Resource resource,List<PlatParam> platParamList, List<PlatformComponentInfoVO> platformComponentInfoList) {
        PlatformTypeInfoVO platformTypeInfo = new PlatformTypeInfoVO();

        platformTypeInfo.setName(platType.getName());
        platformTypeInfo.setSide(platType.getSide());
        platformTypeInfo.setState(platType.getState());
        platformTypeInfo.setModel3d(platType.getModel3d());

        if (ObjectUtil.isNotNull(resource)) {
            platformTypeInfo.setModel3dName(resource.getName());
        }


        List<ParameterVO> parameterList = BeanUtil.copyToList(platParamList, ParameterVO.class);
        platformTypeInfo.setParameters(parameterList);

        List<PlatformTypeInfoVO.ComponentInfo> componentList = new ArrayList<>();
        PlatformTypeInfoVO.ComponentInfo componentInfo;
        for (PlatformComponentInfoVO platformComponentInfo : platformComponentInfoList) {
            componentInfo = new PlatformTypeInfoVO.ComponentInfo();
            componentList.add(componentInfo);
            componentInfo.setName(platformComponentInfo.getName());
            componentInfo.setCustomName(platformComponentInfo.getCustomName());
            componentInfo.setType(platformComponentInfo.getType());
            componentInfo.setModelTypeName(platformComponentInfo.getModelTypeName());
            componentInfo.setTemplate(platformComponentInfo.getTemplate());

            parameterList = BeanUtil.copyToList(platformComponentInfo.getPlatComponentParamList(), ParameterVO.class);
            componentInfo.setParameters(parameterList);
        }
//        Map<String, List<PlatformTypeInfoVO.ComponentInfo>> componentMap = CollUtils.groupBy(componentList, PlatformTypeInfoVO.ComponentInfo::getModelTypeName);
        platformTypeInfo.setComponents(componentList);
        return platformTypeInfo;
    }


    private PlatType validateExist(Long id) {
        PlatType platType = getById(id);
        if (ObjectUtil.isNull(platType)) {
            throw new ServiceException("平台类型不存在");
        }
        return platType;
    }
}




