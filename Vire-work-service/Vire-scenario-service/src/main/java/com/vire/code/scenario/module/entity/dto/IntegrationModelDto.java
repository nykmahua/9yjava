package com.vire.code.scenario.module.entity.dto;

import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.model.ParaModule;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/27 10:12
 */
@Data
public class IntegrationModelDto {

    /**
     * 是否集成模型
     */
    private boolean isIntegration;

    /**
     * 是否原生类型
     */
    private boolean isNative;

    private ModelCategoryForm categoryForm;
    /**
     * 不是原生类型时，存在该值进行使用
     */
    private ParaModule paraModule;
}
