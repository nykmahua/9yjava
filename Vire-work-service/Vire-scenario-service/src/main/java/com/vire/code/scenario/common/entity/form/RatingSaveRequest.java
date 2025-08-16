package com.vire.code.scenario.common.entity.form;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RatingSaveRequest {

    @ApiModelProperty(value = "评分")
    private Integer rating;

    @ApiModelProperty(value = "类型")
    private Integer type;

    @ApiModelProperty(value = "业务ID")
    private Long businessId;

    @ApiModelProperty(value = "维度")
    private Integer dim;

}
