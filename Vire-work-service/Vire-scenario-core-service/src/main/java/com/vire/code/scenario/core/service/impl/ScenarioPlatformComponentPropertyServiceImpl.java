package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentPropertyAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentPropertyEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentPropertySearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentProperty;
import com.vire.code.scenario.core.entity.vo.scenario.platform.PlatformComponentPropertyVO;
import com.vire.code.scenario.core.enums.LabelTypeEnum;
import com.vire.code.scenario.core.enums.UnitTypeEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentPropertyMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentPropertyService;
import com.vire.code.scenario.core.utils.CollUtils;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;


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


    @PostConstruct
    public void init() {
        PlatformComponentPropertyAddForm addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("azimuth_slew_limits");
//        addForm.setLabel("方位角旋转最大值");
//        addForm.setPropertyName("azimuthMax");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);
//
//        addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("azimuth_slew_limits");
//        addForm.setLabel("方位角旋转最小值");
//        addForm.setPropertyName("azimuthMin");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);
//
//        addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("elevation_slew_limits");
//        addForm.setLabel("俯仰角旋转最小值");
//        addForm.setPropertyName("elevationMin");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);
//
//        addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("elevation_slew_limits");
//        addForm.setLabel("俯仰角旋转最大值");
//        addForm.setPropertyName("elevationMax");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);

        addForm = new PlatformComponentPropertyAddForm();
        initDefaultProperty(addForm);
        addForm.setCommand("on");
        addForm.setLabel("开关");
        addForm.setPropertyName("on");
        addForm.setLabelType(LabelTypeEnum.SWITCH.getName());
        addForm.setExistUnit(CommonConstants.FALSE.toString());
        addForm.setBeLongTo("ArticulatedPart");
        addForm.setIsVisible(CommonConstants.FALSE.toString());
        savePlatformComponentProperty(addForm);

//        addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("pitch");
//        addForm.setLabel("俯仰角");
//        addForm.setPropertyName("pitch");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);
//
//        addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("roll");
//        addForm.setLabel("滚转角");
//        addForm.setPropertyName("roll");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);
//
//
//        addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("tilt");
//        addForm.setLabel("倾斜角");
//        addForm.setPropertyName("tilt");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);
//
//        addForm = new PlatformComponentPropertyAddForm();
//        initDefaultProperty(addForm);
//        addForm.setCommand("yaw");
//        addForm.setLabel("偏航角");
//        addForm.setPropertyName("yaw");
//        addForm.setLabelType(LabelTypeEnum.DECIMAL.getName());
//        addForm.setExistUnit(CommonConstants.TRUE.toString());
//        addForm.setUnitType(UnitTypeEnum.ANGLE.getValueType());
//        addForm.setDefaultUnit(UnitTypeEnum.ANGLE.getDefaultUnit());
//        addForm.setBeLongTo("ArticulatedPart");
//        addForm.setIsVisible(CommonConstants.FALSE.toString());
//        savePlatformComponentProperty(addForm);

    }

    private void initDefaultProperty(PlatformComponentPropertyAddForm addForm) {
        addForm.setComponentType("WSF_BRAWLER_FUEL");
    }

    @Override
    public void savePlatformComponentProperty(PlatformComponentPropertyAddForm platformComponentPropertyAddForm) {
        ScenarioPlatformComponentProperty platformComponentProperty = BeanUtil.toBean(platformComponentPropertyAddForm, ScenarioPlatformComponentProperty.class);
        save(platformComponentProperty);
    }

    @Override
    public void editPlatformComponentProperty(PlatformComponentPropertyEditForm platformComponentPropertyEditForm) {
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
    public List<PlatformComponentPropertyVO> selectPlatformComponentPropertyVOList(PlatformComponentPropertySearchForm platformComponentPropertySearchForm) {
        List<ScenarioPlatformComponentProperty> componentPropertyList = selectListByComponentTypeList(Collections.singletonList(platformComponentPropertySearchForm.getComponentType()));
        return BeanUtil.copyToList(componentPropertyList,PlatformComponentPropertyVO.class);
    }

    @Override
    public Map<String, List<ScenarioPlatformComponentProperty>> selectMapByComponentTypeList(List<String> componentTypeList) {
        List<ScenarioPlatformComponentProperty> componentPropertyList = selectListByComponentTypeList(componentTypeList);
        return CollUtils.groupBy(componentPropertyList,ScenarioPlatformComponentProperty::getComponentType);
    }

    private List<ScenarioPlatformComponentProperty> selectListByComponentTypeList(List<String> componentTypeList) {
        LambdaQueryWrapper<ScenarioPlatformComponentProperty> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatformComponentProperty.class)
                .in(ScenarioPlatformComponentProperty::getComponentType, componentTypeList);
        return list(queryWrapper);
    }
}
