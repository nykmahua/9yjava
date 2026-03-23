package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.ModelTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.Model;
import com.vire.code.scenario.module.entity.model.ModelType;
import com.vire.code.scenario.module.entity.vo.ModelTypeTreeVo;
import com.vire.code.scenario.module.entity.vo.ModelTypeVo;
import com.vire.code.scenario.module.entity.vo.ModelVo;
import com.vire.code.scenario.module.mapper.ModelMapper;
import com.vire.code.scenario.module.service.IModelTypeService;
import com.vire.code.scenario.module.mapper.ModelTypeMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ModelTypeServiceImpl extends ServiceImpl<ModelTypeMapper, ModelType>
        implements IModelTypeService {

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public List<ModelTypeTreeVo> getTree(String keyword) {
        List<ModelTypeTreeVo> types = getList(null).stream()
                .map(type -> {
                    ModelTypeTreeVo typeTree = new ModelTypeTreeVo();
                    BeanUtils.copyProperties(type, typeTree);
                    return typeTree;
                })
                .collect(Collectors.toList());
        Map<Long, List<ModelVo>> models = getModels(keyword);
        types.forEach(type -> type.setModels(models.get(type.getId())));
        return types;
    }

    private Map<Long, List<ModelVo>> getModels(String keyword) {
        LambdaQueryWrapper<Model> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(Model::getName, keyword);
        }
        return modelMapper.selectList(query).stream().map(e -> {
            ModelVo vo = new ModelVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.groupingBy(ModelVo::getTypeId));
    }

    @Override
    public List<ModelTypeVo> getList(String keyword) {
        LambdaQueryWrapper<ModelType> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query.like(ModelType::getName, keyword);
        }

        List<ModelTypeVo> modelTypes = baseMapper.selectList(query).stream().map(e -> {
            ModelTypeVo vo = new ModelTypeVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return modelTypes;
    }

    @Override
    public ModelTypeVo get(Long id) {
        ModelType modelType = baseMapper.selectById(id);
        ModelTypeVo modelTypeVo = new ModelTypeVo();
        BeanUtils.copyProperties(modelType, modelTypeVo);
        return modelTypeVo;
    }

    @Override
    public long create(ModelTypeCreateRequest request) {
        validateNameExist(request.getName(),null);
        ModelType modelType = new ModelType();
        BeanUtils.copyProperties(request, modelType);
        baseMapper.insert(modelType);
        return modelType.getId();
    }

    private void validateNameExist(String name, Long id) {
        LambdaQueryWrapper<ModelType> queryWrapper = Wrappers.lambdaQuery(ModelType.class)
                .eq(ModelType::getName, name)
                .ne(ObjectUtil.isNotNull(id), ModelType::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("名称不能重复");
        }
    }

    @Override
    public void modify(Long id, ModelTypeModifyRequest request) {
        ModelType modelType = baseMapper.selectById(id);
        if (modelType == null) {
            throw new ServiceException("模型类型不存在");
        }
        validateNameExist(request.getName(),id);
        ModelType newModelType = new ModelType();
        BeanUtils.copyProperties(request, newModelType);
        newModelType.setId(id);

        baseMapper.updateById(newModelType);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public Map<Long, ModelType> selectMap() {
        List<ModelType> list = list();
        return CollUtils.listToMap(list,ModelType::getId);
    }

}




