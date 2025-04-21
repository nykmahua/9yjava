package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/14 14:04
 */
@Data
@ApiModel(value = "引用了组件的平台")
public class UsedPlatformVo {
    private Long platId;
    private String platName;
    private String platSourceFile;

    /**
     * 组件的名称
     */
    private String componentType;
    /**
     * 组件挂载在平台上的自定义名称
     */
    private String componentName;
    /**
     * 组件的类型 [commType, sensorType, processorType,......]
     */
    private String type;
}
