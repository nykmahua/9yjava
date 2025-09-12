package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class PlatComponentVo {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("平台类型ID")
    @JsonIgnore
    private Long platTypeId;

    @ApiModelProperty("组件ID")
    private Long componentId;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String displayName;

}