package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateFromTplRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.*;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.IPlatComponentService;
import com.vire.code.scenario.module.service.IPlatTypeService;
import com.vire.code.scenario.module.service.IResourceService;
import com.vire.code.scenario.module.utils.script.ScriptUtil;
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

    private final IPlatComponentService platComponentService;

    private final IResourceService resourceService;

    public PlatTypeServiceImpl(PlatParamMapper platParamMapper,
                               PlatComponentMapper platComponentMapper,
                               PlatComponentParamMapper platComponentParamMapper,
                               PlatCategoryMapper platCategoryMapper,
                               IPlatComponentService platComponentService, IResourceService resourceService) {
        this.platParamMapper = platParamMapper;
        this.platComponentMapper = platComponentMapper;
        this.platComponentParamMapper = platComponentParamMapper;
        this.platCategoryMapper = platCategoryMapper;
        this.platComponentService = platComponentService;
        this.resourceService = resourceService;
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
        if (!tree.isEmpty()) {
            PlatTypeTreeVo topNode = tree.get(0);
            if (topNode.getId() == -1) {
                return Collections.singletonList(topNode);
            }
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
        Long parentId = request.getParentId();
        Long categoryId = request.getCategoryId();
        Long templateId = request.getTemplateId();

        String parentUuid = null;
        String categoryUuid = null;
        String templateUuid = null;

        if (parentId != null) {
            PlatType parentPlatType = baseMapper.selectById(parentId);
            parentUuid = parentPlatType.getParentUuid();
        }
        if (categoryId != null) {
            PlatCategory platCategory = platCategoryMapper.selectById(categoryId);
            categoryUuid = platCategory.getUuid();
        }
        if (templateId != null) {
            PlatType templatePlatType = baseMapper.selectById(templateId);
            templateUuid = templatePlatType.getUuid();
        }

        PlatType platType = new PlatType();
        BeanUtils.copyProperties(request, platType);
        platType.setUuid(IdUtil.uuid());
        platType.setParentUuid(parentUuid);
        platType.setCategoryUuid(categoryUuid);
        platType.setTemplateUuid(templateUuid);
        platType.setTemplateType(true);
        baseMapper.insert(platType);
        createParams(request.getTemplate(), platType.getId(), platType.getUuid());
        return platType.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public long createFromTemplate(PlatTypeCreateFromTplRequest request) {
        return copy(request.getTemplateId(), request.getCategoryId(), request.getName());
    }

    private void createParams(String template, long platTypeId, String platTypeUuid) {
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

        ScriptUtil.extractParams(template).stream().map(scriptParam -> {
            String name = scriptParam.getName();
            String defaultValue = scriptParam.getDefaultValue();
            String defaultUnit = scriptParam.getDefaultUnit();
            if (!paramMap.containsKey(name)) {
                PlatParam p = new PlatParam();
                p.setUuid(IdUtil.uuid());
                p.setName(name);
                p.setDefaultValue(defaultValue);
                p.setValue(defaultValue);
                p.setUnit(defaultUnit);
                p.setPlatTypeId(platTypeId);
                p.setPlatTypeUuid(platTypeUuid);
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

        createParams(request.getTemplate(), platType.getId(), platType.getUuid());
    }

    private long copy(Long id, Long categoryId, String name) {
        PlatTypeVo originPlatType = get(id, true);

        String categoryUuid = null;
        if (categoryId != null) {
            PlatCategory platCategory = platCategoryMapper.selectById(categoryId);
            categoryUuid = platCategory.getUuid();
        }

        PlatType platType = new PlatType();
        BeanUtils.copyProperties(originPlatType, platType);
        platType.setId(null);
        platType.setUuid(IdUtil.uuid());
        platType.setName(name);
        platType.setCategoryId(categoryId);
        platType.setCategoryUuid(categoryUuid);
        platType.setTemplateId(id);
        platType.setTemplateUuid(platType.getUuid());
        platType.setTemplateType(false);
        baseMapper.insert(platType);
        Long newPlatTypeId = platType.getId();
        String newPlatTypeUuid = platType.getUuid();

        List<PlatParamVo> params = originPlatType.getParams();
        if (params != null) {
            for (PlatParamVo param : params) {
                PlatParam newParam = new PlatParam();
                BeanUtils.copyProperties(param, newParam);
                newParam.setId(null);
                newParam.setUuid(IdUtil.uuid());
                newParam.setPlatTypeId(newPlatTypeId);
                newParam.setPlatTypeUuid(newPlatTypeUuid);
                platParamMapper.insert(newParam);
            }
        }

        List<PlatComponentVo> components = originPlatType.getComponents();
        if (components != null) {
            for (PlatComponentVo component : components) {
                PlatComponent platComponent = new PlatComponent();
                BeanUtils.copyProperties(component, platComponent);
                platComponent.setId(null);
                platComponent.setUuid(IdUtil.uuid());
                platComponent.setPlatTypeId(newPlatTypeId);
                platComponent.setPlatTypeUuid(newPlatTypeUuid);
                platComponentMapper.insert(platComponent);
                long newPlatComponentId = platComponent.getId();
                String newPlatComponentUuid = platComponent.getUuid();

                List<PlatComponentParamVo> cParams = component.getParams();
                if (cParams != null) {
                    for (PlatComponentParamVo param : cParams) {
                        PlatComponentParam newParam = new PlatComponentParam();
                        BeanUtils.copyProperties(param, newParam);
                        newParam.setId(null);
                        newParam.setUuid(IdUtil.uuid());
                        newParam.setComponentId(newPlatComponentId);
                        newParam.setComponentUuid(newPlatComponentUuid);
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

}




