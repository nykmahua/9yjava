package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.AddModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.form.EditModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.form.EquivalentPlatformCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ModelPlatformParameterForm;
import com.vire.code.scenario.scenario.entity.model.ModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.vo.ModelPlatformParameterVO;

import java.util.List;

/**
 * <p>
 * 平台模型参数表 服务类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-10-21 09:25:44
 */
public interface IModelPlatformParameterService extends IService<ModelPlatformParameter> {

    /**
     * 获取平台参数列表
     * @param request
     * @return
     */
    List<ModelPlatformParameterVO> getModelPlatformParameterList(ModelPlatformParameterForm request);

    /**
     * 编辑平台参数
     * @param request
     */
    void editModelPlatformParameter(EditModelPlatformParameter request);

    /**
     * 校验名称是否存在
     * @param name
     * @param id
     */
    void validateNameExist(String name,Long id);

    /**
     * 删除平台参数
     * @param id
     */
    void deleteModelPlatformParameter(Long id);

    /**
     * 保存平台参数
     * @param request
     */
    void saveModelPlatformParameter(AddModelPlatformParameter request);

    /**
     * 获取等效模型数据
     * @param id
     * @return
     */
    ModelPlatformParameterVO getModelPlatformParameter(Long id);
}
