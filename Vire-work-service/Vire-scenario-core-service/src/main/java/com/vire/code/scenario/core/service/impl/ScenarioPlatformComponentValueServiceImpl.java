package com.vire.code.scenario.core.service.impl;



import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentValueAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentValue;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentValueMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentValueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * <p>
 * 想定平台组件属性值表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-22 15:19:46
 */
@Service
public class ScenarioPlatformComponentValueServiceImpl extends ServiceImpl<ScenarioPlatformComponentValueMapper, ScenarioPlatformComponentValue> implements IScenarioPlatformComponentValueService {


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlatformComponentValue(ScenarioPlatformComponentValueAddForm platformComponentValueAddForm) {
        ScenarioPlatformComponentValue platformComponentValue = getByScenarioIdAndComponentIdAndComponentPropertyId(platformComponentValueAddForm.getScenarioId(), platformComponentValueAddForm.getComponentId(), platformComponentValueAddForm.getComponentPropertyId());
        if (ObjectUtil.isNotNull(platformComponentValue)) {
            BeanUtil.copyProperties(platformComponentValueAddForm,platformComponentValue);
        } else {
            platformComponentValue = BeanUtil.toBean(platformComponentValueAddForm, ScenarioPlatformComponentValue.class);
        }
        saveOrUpdate(platformComponentValue);
    }

    private ScenarioPlatformComponentValue getByScenarioIdAndComponentIdAndComponentPropertyId(Long scenarioId,Long componentId,Long componentPropertyId) {
        LambdaQueryWrapper<ScenarioPlatformComponentValue> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatformComponentValue.class)
                .eq(ScenarioPlatformComponentValue::getScenarioId, scenarioId)
                .eq(ScenarioPlatformComponentValue::getComponentId, componentId)
                .eq(ScenarioPlatformComponentValue::getComponentPropertyId, componentPropertyId);
        return getOne(queryWrapper);
    }
}
