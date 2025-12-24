package com.vire.code.scenario.core.service.impl;



import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentValueAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentValue;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentValueMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentValueService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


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

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlatformComponentValue(ScenarioPlatformComponentValueAddForm platformComponentValueAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(platformComponentValueAddForm.getScenarioId());
        List<ScenarioPlatformComponentValueAddForm.Property> propertyList = platformComponentValueAddForm.getPropertyList();
        List<ScenarioPlatformComponentValue> componentValueList = convertScenarioPlatformComponentValue(propertyList, platformComponentValueAddForm.getScenarioId(), platformComponentValueAddForm.getPlatformId(), platformComponentValueAddForm.getComponentId(), versionId);
        saveOrUpdateBatch(componentValueList);
    }

    @Override
    public Map<Long, List<ScenarioPlatformComponentValue>> selectMapByScenarioIdAndVersionIdAndPlatformId(Long scenarioId, Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformComponentValue> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId,null,null);
        List<ScenarioPlatformComponentValue> componentValueList = list(queryWrapper);
        return CollUtils.groupBy(componentValueList,ScenarioPlatformComponentValue::getComponentId);
    }

    @Override
    public void remove(Long scenarioId, Long platformId, Long componentId) {
        LambdaQueryWrapper<ScenarioPlatformComponentValue> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId, componentId, null);
        remove(queryWrapper);
    }

    private List<ScenarioPlatformComponentValue> convertScenarioPlatformComponentValue(List<ScenarioPlatformComponentValueAddForm.Property> propertyList,Long scenarioId,Long platformId,Long componentId,Long versionId) {
        if (CollUtils.isEmpty(propertyList)) {
            return new ArrayList<>();
        }
        List<ScenarioPlatformComponentValue> result = new ArrayList<>();
        ScenarioPlatformComponentValue platformComponentValue;
        for (ScenarioPlatformComponentValueAddForm.Property property : propertyList) {
            platformComponentValue = new ScenarioPlatformComponentValue();
            platformComponentValue.setId(property.getBusinessId());
            result.add(platformComponentValue);
            platformComponentValue.setScenarioId(scenarioId);
            platformComponentValue.setPlatformId(platformId);
            platformComponentValue.setComponentId(componentId);
            platformComponentValue.setComponentPropertyId(property.getId());
            platformComponentValue.setVersionId(versionId);
            platformComponentValue.setPropertyValue(property.getValue());
            platformComponentValue.setPropertyUnit(property.getUnit());
        }
        return result;
    }

    private ScenarioPlatformComponentValue getByScenarioIdAndComponentIdAndComponentPropertyId(Long scenarioId,Long componentId,Long componentPropertyId) {
        LambdaQueryWrapper<ScenarioPlatformComponentValue> queryWrapper = buildLambdaQueryWrapper(scenarioId, null, componentId, componentPropertyId);
        return getOne(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioPlatformComponentValue> buildLambdaQueryWrapper(Long scenarioId,Long platformId,Long componentId,Long componentPropertyId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformComponentValue.class)
                .eq(ScenarioPlatformComponentValue::getScenarioId,scenarioId)
                .eq(ScenarioPlatformComponentValue::getVersionId,versionId)
                .eq(ObjectUtil.isNotNull(platformId),ScenarioPlatformComponentValue::getPlatformId,platformId)
                .eq(ObjectUtil.isNotNull(componentId),ScenarioPlatformComponentValue::getComponentId,componentId)
                .eq(ObjectUtil.isNotNull(componentPropertyId),ScenarioPlatformComponentValue::getComponentPropertyId,componentPropertyId);
    }
}
