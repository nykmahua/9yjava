package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.module.entity.form.ModelCreateFromTplRequest;
import com.vire.code.scenario.module.entity.form.ModelCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelModifyRequest;
import com.vire.code.scenario.module.entity.model.Model;
import com.vire.code.scenario.module.entity.model.ModelParam;
import com.vire.code.scenario.module.entity.model.ModelType;
import com.vire.code.scenario.module.entity.vo.ModelInfoVO;
import com.vire.code.scenario.module.entity.vo.ModelParamVo;
import com.vire.code.scenario.module.entity.vo.ModelVo;
import com.vire.code.scenario.module.entity.vo.TemplateParamVo;
import com.vire.code.scenario.module.mapper.ModelMapper;
import com.vire.code.scenario.module.mapper.ModelParamMapper;
import com.vire.code.scenario.module.mapper.ModelTypeMapper;
import com.vire.code.scenario.module.service.IModelService;
import com.vire.code.scenario.module.service.IModelTypeService;
import com.vire.code.scenario.module.service.ITemplateParamService;
import com.vire.code.scenario.module.utils.script.ScriptUtil;
import com.vire.code.scenario.scenario.entity.vo.ModelTreeVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotBlank;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, Model>
        implements IModelService {

    @Autowired
    private ModelParamMapper modelParamMapper;

    @Autowired
    private ModelTypeMapper modelTypeMapper;

    @Autowired
    private IModelTypeService modelTypeService;

    @Autowired
    private ITemplateParamService templateParamService;

    @Override
    public List<ModelVo> getList(Long modelTypeId, String type, Boolean templateType, String keyword) {
        LambdaQueryWrapper<Model> query = Wrappers.lambdaQuery();
        if (modelTypeId != null) {
            query = query.eq(Model::getTypeId, modelTypeId);
        }
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(Model::getName, keyword);
        }
        if (StringUtils.isNotBlank(type)) {
            query = query.eq(Model::getType, type);
        }
        if (templateType != null) {
            query = query.eq(Model::getTemplateType, templateType);
        }

        List<ModelVo> models = baseMapper.selectList(query).stream().map(e -> {
            ModelVo vo = new ModelVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return models;
    }

    @Override
    public List<ModelTreeVo> getTree(String keyword) {
        LambdaQueryWrapper<Model> query = Wrappers.<Model>lambdaQuery().eq(Model::getTemplateType, false);
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(Model::getName, keyword);
        }
        List<Model> models = baseMapper.selectList(query);
        List<ModelType> categories = modelTypeMapper.selectList(Wrappers.emptyWrapper());

        List<ModelTreeVo> tCategories = getCategories(categories);
        List<ModelTreeVo> tTypes = getTypes(models);
        List<ModelTreeVo> tComponents = getComponents(models);

        List<ModelTreeVo> treeNodes = new ArrayList<>();
        treeNodes.addAll(tCategories);
        treeNodes.addAll(tTypes);
        treeNodes.addAll(tComponents);

        return TreeBuilder.build(treeNodes,
                ModelTreeVo::getUniqueId,
                ModelTreeVo::getParent,
                ModelTreeVo::getChildren,
                ModelTreeVo::setChildren);
    }


    private List<ModelTreeVo> getCategories(List<ModelType> categories) {
        List<ModelTreeVo> modelTreeVos = new ArrayList<>();
        for (ModelType category : categories) {
            ModelTreeVo modelTreeVo = new ModelTreeVo();
            modelTreeVo.setId(category.getId());
            modelTreeVo.setName(category.getName());
            modelTreeVo.setType(ModelTreeVo.Type.CATEGORY);
            modelTreeVo.setUniqueId(ModelTreeVo.Type.CATEGORY + "_" + category.getId());
            modelTreeVos.add(modelTreeVo);
        }
        return modelTreeVos;
    }


    private List<ModelTreeVo> getTypes(List<Model> models) {
        Map<String, Boolean> exsitingTypeMap = new HashMap<>();
        List<ModelTreeVo> modelTreeVos = new ArrayList<>();
        for (Model model : models) {
            String type = model.getType();
            if (exsitingTypeMap.containsKey(type)) {
                continue;
            }
            exsitingTypeMap.put(type, true);

            ModelTreeVo modelTreeVo = new ModelTreeVo();
            modelTreeVo.setId(null);
            modelTreeVo.setName(type);
            modelTreeVo.setType(ModelTreeVo.Type.WSF_TYPE);
            modelTreeVo.setUniqueId(ModelTreeVo.Type.WSF_TYPE + "_" + model.getTypeId() + "_" + type);
            modelTreeVo.setParent(ModelTreeVo.Type.CATEGORY + "_" + model.getTypeId());
            modelTreeVos.add(modelTreeVo);
        }
        return modelTreeVos;
    }

    private List<ModelTreeVo> getComponents(List<Model> models) {
        List<ModelTreeVo> modelTreeVos = new ArrayList<>();
        for (Model model : models) {
            ModelTreeVo modelTreeVo = new ModelTreeVo();
            modelTreeVo.setId(model.getId());
            modelTreeVo.setName(model.getName());
            modelTreeVo.setType(ModelTreeVo.Type.COMPONENT);
            modelTreeVo.setParent(ModelTreeVo.Type.WSF_TYPE + "_" + model.getTypeId() + "_" + model.getType());
            modelTreeVo.setUniqueId(ModelTreeVo.Type.COMPONENT + "_" + model.getId());
            modelTreeVos.add(modelTreeVo);
        }
        return modelTreeVos;
    }

    @Override
    public ModelVo get(Long id) {
        Model model = baseMapper.selectById(id);
        if (model == null) {
            throw new ServiceException("模型不存在");
        }
        ModelVo modelVo = new ModelVo();
        BeanUtils.copyProperties(model, modelVo);
        List<ModelParamVo> params = getParams(id);
        modelVo.setParams(params);
        return modelVo;
    }

    private List<ModelParamVo> getParams(Long modelId) {
        LambdaQueryWrapper<ModelParam> query = Wrappers.<ModelParam>lambdaQuery().eq(ModelParam::getModelId, modelId);
        List<ModelParamVo> modelParams = modelParamMapper.selectList(query).stream().map(e -> {
            ModelParamVo vo = new ModelParamVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return modelParams;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public long create(ModelCreateRequest request) {
        validateNameExist(request.getName(),null);
        Model model = new Model();
        BeanUtils.copyProperties(request, model);
        model.setTemplateType(true);
        baseMapper.insert(model);
        createParams(request.getType(), request.getTemplate(), model.getId());
        return model.getId();
    }

    private void validateNameExist(@NotBlank(message = "名称不可为空") String name, Long id) {
        LambdaQueryWrapper<Model> queryWrapper = Wrappers.lambdaQuery(Model.class)
                .eq(Model::getName, name)
                .ne(ObjectUtil.isNotNull(id), Model::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("名称重复");
        }
    }

    private void createParams(String type, String template, long modelId) {
        if (StringUtils.isBlank(template)) {
            return;
        }

        List<ModelParam> params = modelParamMapper.selectList(Wrappers.<ModelParam>lambdaQuery()
                .select(ModelParam::getName)
                .eq(ModelParam::getModelId, modelId)
        );

        Map<String, Boolean> paramMap = new HashMap<>();
        for (ModelParam param : params) {
            paramMap.put(param.getName(), true);
        }

        Map<String, TemplateParamVo> templateParams = templateParamService.getMap(type);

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
                ModelParam p = new ModelParam();
                p.setName(name);
                p.setDisplayName(displayName);
                p.setValueType(valueType);
                p.setValue(defaultValue);
                p.setDefaultValue(defaultValue);
                p.setCandidateValues(candidateValues);
                p.setUnit(defaultUnit);
                p.setCandidateUnits(candidateUnits);
                p.setModelId(modelId);
                return p;
            }
            return null;
        }).filter(Objects::nonNull).forEach(p -> modelParamMapper.insert(p));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public long createFromTemplate(ModelCreateFromTplRequest request) {
        Long id = request.getTemplateId();
        String name = request.getName();
        String type = request.getType();

        ModelVo oriModel = get(id);

        Model model = new Model();
        BeanUtils.copyProperties(oriModel, model);
        model.setId(null);
        model.setName(name);
        model.setType(type);
        model.setTemplateType(false);
        model.setTemplateId(id);
        baseMapper.insert(model);
        Long newModelId = model.getId();

        List<ModelParamVo> oriParams = oriModel.getParams();
        for (ModelParamVo oriParam : oriParams) {
            ModelParam newParam = new ModelParam();
            BeanUtils.copyProperties(oriParam, newParam);
            newParam.setId(null);
            newParam.setModelId(newModelId);
            modelParamMapper.insert(newParam);
        }

        return newModelId;
    }

    @Override
    public void modify(Long id, ModelModifyRequest request) {
        validateNameExist(request.getName(),id);
        Model model = baseMapper.selectById(id);
        if (model == null) {
            throw new ServiceException("模型不存在");
        }

        Model newModel = new Model();
        BeanUtils.copyProperties(request, newModel);
        newModel.setId(id);

        baseMapper.updateById(newModel);

        createParams(request.getType(), request.getTemplate(), model.getId());
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public Map<Long, ModelInfoVO> selectMapByPlatComponentId(List<Long> componentIdList) {
        if (CollUtils.isEmpty(componentIdList)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<Model> queryWrapper = Wrappers.lambdaQuery(Model.class)
                .in(Model::getId, componentIdList);
        List<Model> list = list(queryWrapper);
        if (CollUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }

        Map<Long, ModelType> modelTypeMap = modelTypeService.selectMap();
        List<ModelInfoVO> modelInfoList = BeanUtil.copyToList(list, ModelInfoVO.class);
        for (ModelInfoVO modelInfoVO : modelInfoList) {
            if (modelTypeMap.containsKey(modelInfoVO.getTypeId())) {
                ModelType modelType = modelTypeMap.get(modelInfoVO.getTypeId());
                modelInfoVO.setModelTypeName(modelType.getName());
            }
        }
        return CollUtils.listToMap(modelInfoList, ModelInfoVO::getId);
    }

    @Override
    public List<Model> selectListNotTemplate() {
        LambdaQueryWrapper<Model> queryWrapper = Wrappers.lambdaQuery(Model.class)
                .eq(Model::getTemplateType, 0);
        return list(queryWrapper);
    }

    @Override
    public ModelVo getModelByNameAndType(String name, String modelTypeName) {
        ModelType modelType = modelTypeMapper.selectOne(
                Wrappers.<ModelType>lambdaQuery().eq(ModelType::getName, modelTypeName).last("limit 1")
        );
        if (modelType == null) {
            log.error("类型{}不存在", modelTypeName);
            throw new ServiceException("类型" + modelTypeName + "不存在");
        }
        Model model = baseMapper.selectOne(Wrappers.<Model>lambdaQuery().eq(Model::getName, name).last("limit 1"));
        if (model == null) {
            log.error("模型{}不存在", name);
            throw new ServiceException("模型" + name + "不存在");
        }
        ModelVo modelVo = new ModelVo();
        BeanUtils.copyProperties(model, modelVo);
        return modelVo;
    }

}




