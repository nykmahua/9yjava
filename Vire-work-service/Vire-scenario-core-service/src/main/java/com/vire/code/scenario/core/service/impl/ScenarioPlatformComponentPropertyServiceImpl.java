package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertyAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertyEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertySearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentProperty;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentValue;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentPropertyVO;
import com.vire.code.scenario.core.enums.LabelTypeEnum;
import com.vire.code.scenario.core.enums.UnitTypeEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentPropertyMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentPropertyService;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentValueService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


/**
 * <p>
 * 平台组件属性表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-22 14:57:05
 */
@Service
public class ScenarioPlatformComponentPropertyServiceImpl extends ServiceImpl<ScenarioPlatformComponentPropertyMapper, ScenarioPlatformComponentProperty> implements IScenarioPlatformComponentPropertyService {

    @Override
    public void savePlatformComponentProperty(ScenarioPlatformComponentPropertyAddForm platformComponentPropertyAddForm) {
        ScenarioPlatformComponentProperty platformComponentProperty = BeanUtil.toBean(platformComponentPropertyAddForm, ScenarioPlatformComponentProperty.class);
        save(platformComponentProperty);
    }

    @Override
    public void editPlatformComponentProperty(ScenarioPlatformComponentPropertyEditForm platformComponentPropertyEditForm) {
        ScenarioPlatformComponentProperty platformComponentProperty = BeanUtil.toBean(platformComponentPropertyEditForm, ScenarioPlatformComponentProperty.class);
        updateById(platformComponentProperty);
    }

    @Override
    public void delete(Long id) {
        LambdaUpdateWrapper<ScenarioPlatformComponentProperty> updateWrapper = Wrappers.lambdaUpdate(ScenarioPlatformComponentProperty.class)
                .eq(ScenarioPlatformComponentProperty::getId, id)
                .set(ScenarioPlatformComponentProperty::getIsDelete, CommonConstants.TRUE);
        update(updateWrapper);
    }

    @Override
    public List<ScenarioPlatformComponentPropertyVO> selectPlatformComponentPropertyVOList(ScenarioPlatformComponentPropertySearchForm platformComponentPropertySearchForm) {
        List<ScenarioPlatformComponentProperty> componentPropertyList = selectListByComponentTypeList(Collections.singletonList(platformComponentPropertySearchForm.getComponentType()));
        return BeanUtil.copyToList(componentPropertyList, ScenarioPlatformComponentPropertyVO.class);
    }

    @Override
    public Map<String, List<ScenarioPlatformComponentProperty>> selectMapByComponentTypeList(List<String> componentTypeList) {
        if (CollUtils.isEmpty(componentTypeList)) {
            return Collections.emptyMap();
        }
        List<ScenarioPlatformComponentProperty> componentPropertyList = selectListByComponentTypeList(componentTypeList);
        return CollUtils.groupBy(componentPropertyList,ScenarioPlatformComponentProperty::getComponentType);
    }

    @Override
    public List<ScenarioPlatformComponentPropertyVO> convertScenarioPlatformComponentPropertyVO(List<ScenarioPlatformComponentProperty> componentPropertyList,List<ScenarioPlatformComponentValue> componentValueList) {
        Map<Long, ScenarioPlatformComponentValue> platformComponentValueMap = CollUtils.listToMap(componentValueList, ScenarioPlatformComponentValue::getComponentPropertyId, Function.identity());
        List<ScenarioPlatformComponentPropertyVO> result = new ArrayList<>();
        ScenarioPlatformComponentPropertyVO componentPropertyVO;
        for (ScenarioPlatformComponentProperty scenarioPlatformComponentProperty : componentPropertyList) {
            componentPropertyVO = BeanUtil.toBean(scenarioPlatformComponentProperty,ScenarioPlatformComponentPropertyVO.class);
            result.add(componentPropertyVO);
            componentPropertyVO.setName(scenarioPlatformComponentProperty.getPropertyName());
            componentPropertyVO.setType(LabelTypeEnum.getType(scenarioPlatformComponentProperty.getLabelType()));
            componentPropertyVO.setIsVisible(CommConstants.NO.equals(scenarioPlatformComponentProperty.getIsVisible()));
            componentPropertyVO.setValue(scenarioPlatformComponentProperty.getDefaultValue());
            componentPropertyVO.setUnit(scenarioPlatformComponentProperty.getDefaultUnit());
            componentPropertyVO.setValueType(scenarioPlatformComponentProperty.getUnitType());

            if (platformComponentValueMap.containsKey(scenarioPlatformComponentProperty.getId())) {
                ScenarioPlatformComponentValue componentValue = platformComponentValueMap.get(scenarioPlatformComponentProperty.getId());
                componentPropertyVO.setValue(componentValue.getPropertyValue());
                componentPropertyVO.setUnit(componentValue.getPropertyUnit());
                componentPropertyVO.setBusinessId(componentValue.getId());
            }
        }
        return result;
    }

    private List<ScenarioPlatformComponentProperty> selectListByComponentTypeList(List<String> componentTypeList) {
        LambdaQueryWrapper<ScenarioPlatformComponentProperty> queryWrapper = buildLambdaQueryWrapper(componentTypeList);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioPlatformComponentProperty> buildLambdaQueryWrapper(List<String> componentTypeList) {
        return Wrappers.lambdaQuery(ScenarioPlatformComponentProperty.class)
                .in(ScenarioPlatformComponentProperty::getComponentType, componentTypeList);
    }
}
