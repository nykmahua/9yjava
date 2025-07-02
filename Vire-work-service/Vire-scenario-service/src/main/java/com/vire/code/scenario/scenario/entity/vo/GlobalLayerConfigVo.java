package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "全局配置项")
@Data
public class GlobalLayerConfigVo {
    @ApiModelProperty(value = "主键")
    private Long id;
    @ApiModelProperty(value = "名称")
    private String name;
    @ApiModelProperty(value = "是否启用")
    private boolean enabled;
    @ApiModelProperty(value = "配置(json字符串)")
    private String configJson;
}
