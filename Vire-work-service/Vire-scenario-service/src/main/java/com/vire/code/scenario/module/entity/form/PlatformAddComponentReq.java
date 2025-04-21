package com.vire.code.scenario.module.entity.form;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 平台添加组件
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:44
 */
@Data
public class PlatformAddComponentReq {

    /**
     * 模型库名称
     */
    @NotNull(message = "模型库不能为空")
    private Long libraryId;

    /**
     * 平台名称
     */
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    /**
     * 如果是组件的一个实例，传入 componentId，
     * 如果是基类, 传入 classificationId
     */
    private Long componentId;

    private Long classificationId;

    /**
     * 组件自定义名
     */
    @NotBlank(message = "待添加的组件自定义名称不能为空")
    private String componentCustomName;

    /**
     * 组件名
     */
    @NotBlank(message = "待添加的组件名称不能为空")
    private String componentName;

    @NotNull(message = "平台模型ID不能为空")
    private Long platformModelId;

}
