package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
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
    public List<ModelPlatformParameterVO> getModelPlatformParameter(ModelPlatformParameterForm request) {
        List<ModelPlatformParameter> modelPlatformParameterList = list(Wrappers.emptyWrapper());
        return CollUtil.isEmpty(modelPlatformParameterList) ? null : BeanUtil.copyToList(modelPlatformParameterList, ModelPlatformParameterVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editModelPlatformParameter(EquivalentPlatformCreateRequest request) {
        String scenarioEditId = request.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo info = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
        if (info == null) {
            return;
        }
        try {
            EquivalentPlatformHelper.create(info.getLocalPath(),info.getStartUpFile(),request);
        } catch (IOException e) {
            throw new ServiceException("生成等效模型脚本失败");
        }
        // 修改参数
        if (ObjectUtil.isNull(request.getId())) {
            throw new ServiceException("ID为空");
        }
        ModelPlatformParameter platformParameter = BeanUtil.toBean(request, ModelPlatformParameter.class);
        updateById(platformParameter);
    }

    @Override
    public void validateNameExist(String name, Long scenarioId,Long id) {
        LambdaQueryWrapper<ModelPlatformParameter> queryWrapper = Wrappers.lambdaQuery(ModelPlatformParameter.class)
                .eq(ModelPlatformParameter::getName, name)
                .eq(ModelPlatformParameter::getScenarioId, scenarioId)
                .ne(ObjectUtil.isNotNull(id), ModelPlatformParameter::getId, id);
        int count = count(queryWrapper);
        if (count > 0) {
            throw new ServiceException("该模型名称已存在");
        }
    }

    @Override
    public void deleteModelPlatformParameter(EquivalentPlatformCreateRequest request) {
        removeById(request.getId());
    }
}
