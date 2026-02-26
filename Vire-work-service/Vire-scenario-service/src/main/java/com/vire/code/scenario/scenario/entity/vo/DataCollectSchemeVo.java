package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class DataCollectSchemeVo {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "显示名称")
    private String displayName;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "模板")
    private String template;

    @ApiModelProperty(value = "采集指标")
    private List<DataCollectIndexVo> indexes;

}
