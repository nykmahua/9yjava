package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.AddModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.form.EditModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.form.EquivalentPlatformCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ModelPlatformParameterForm;
import com.vire.code.scenario.scenario.entity.model.ModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.vo.ModelPlatformParameterVO;
import com.vire.code.scenario.scenario.mapper.ModelPlatformParameterMapper;
import com.vire.code.scenario.scenario.service.IModelPlatformParameterService;
import com.vire.code.scenario.scenario.utils.EquivalentPlatformHelper;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 平台模型参数表 服务实现类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-10-21 09:25:44
 */
@Service
public class ModelPlatformParameterServiceImpl extends ServiceImpl<ModelPlatformParameterMapper, ModelPlatformParameter> implements IModelPlatformParameterService {

    @Override
    public List<ModelPlatformParameterVO> getModelPlatformParameterList(ModelPlatformParameterForm request) {
        List<ModelPlatformParameter> modelPlatformParameterList = list(Wrappers.emptyWrapper());
        return CollUtil.isEmpty(modelPlatformParameterList) ? null : BeanUtil.copyToList(modelPlatformParameterList, ModelPlatformParameterVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editModelPlatformParameter(EditModelPlatformParameter request) {
        validateExist(request.getId());
        validateNameExist(request.getName(),request.getId());
        ModelPlatformParameter platformParameter = BeanUtil.toBean(request, ModelPlatformParameter.class);
        updateById(platformParameter);
    }

    private ModelPlatformParameter validateExist(Long id) {
        ModelPlatformParameter platformParameter = getById(id);
        if (ObjectUtil.isNull(platformParameter)) {
            throw new ServiceException("等效模型为空");
        }
        return platformParameter;
    }

    @Override
    public void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<ModelPlatformParameter> queryWrapper = Wrappers.lambdaQuery(ModelPlatformParameter.class)
                .eq(ModelPlatformParameter::getName, name)
                .ne(ObjectUtil.isNotNull(id), ModelPlatformParameter::getId, id);
        int count = count(queryWrapper);
        if (count > 0) {
            throw new ServiceException("该模型名称已存在");
        }
    }

    @Override
    public void deleteModelPlatformParameter(Long id) {
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveModelPlatformParameter(AddModelPlatformParameter request) {
        validateNameExist(request.getName(),null);
        ModelPlatformParameter platformParameter = BeanUtil.toBean(request, ModelPlatformParameter.class);
        save(platformParameter);
    }

    @Override
    public ModelPlatformParameterVO getModelPlatformParameter(Long id) {
        ModelPlatformParameter modelPlatformParameter = validateExist(id);
        return BeanUtil.toBean(modelPlatformParameter, ModelPlatformParameterVO.class);
    }
}
