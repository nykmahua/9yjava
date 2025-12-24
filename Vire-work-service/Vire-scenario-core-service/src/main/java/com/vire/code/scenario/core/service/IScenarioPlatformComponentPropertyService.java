package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertyAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertyEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertySearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentProperty;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentValue;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentPropertyVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 平台组件属性表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-22 14:57:05
 */
public interface IScenarioPlatformComponentPropertyService extends IService<ScenarioPlatformComponentProperty> {

    /**
     * 保存平台组件属性信息
     * @param platformComponentPropertyAddForm 数据
     */
    void savePlatformComponentProperty(ScenarioPlatformComponentPropertyAddForm platformComponentPropertyAddForm);

    /**
     * 编辑平台组件属性信息
     * @param platformComponentPropertyEditForm 数据
     */
    void editPlatformComponentProperty(ScenarioPlatformComponentPropertyEditForm platformComponentPropertyEditForm);

    /**
     * 删除
     * @param id id
     */
    void delete(Long id);

    /**
     * 查询属性列表
     * @param platformComponentPropertySearchForm 查询条件
     * @return 组件属性 VO
     */
    List<ScenarioPlatformComponentPropertyVO> selectPlatformComponentPropertyVOList(ScenarioPlatformComponentPropertySearchForm platformComponentPropertySearchForm);

    /**
     * 根据组件类型查询属性 map
     * @param componentTypeList 组件类型集合
     * @return 组件类型列表
     */
    Map<String, List<ScenarioPlatformComponentProperty>> selectMapByComponentTypeList(List<String> componentTypeList);

    /**
     * 转换为 VO 对象
     * @param componentPropertyList 组件属性列表
     * @param componentValueList 属性值列表
     * @return 组件属性 VO
     */
    List<ScenarioPlatformComponentPropertyVO> convertScenarioPlatformComponentPropertyVO(List<ScenarioPlatformComponentProperty> componentPropertyList,List<ScenarioPlatformComponentValue> componentValueList);
}