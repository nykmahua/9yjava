package com.vire.code.scenario.module.entity.vo.core;

import com.vire.code.scenario.module.entity.model.PlatComponentParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 平台组件详情 VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlatformComponentInfoVO {

    @ApiModelProperty(value = "组件ID")
    private Long id;

    @ApiModelProperty(value = "自定义组件名称")
    private String customName;

    @ApiModelProperty(value = "组件原名称")
    private String name;

    @ApiModelProperty(value = "组件类型;WSF")
    private String type;

    @ApiModelProperty(value = "脚本")
    private String template;

    @ApiModelProperty(value = "模型类型;传感器;运动;处理器")
    private String modelTypeName;

    @ApiModelProperty(value = "模型组件ID")
    private Long modelComponentId;

    private List<PlatComponentParam> platComponentParamList;


}
