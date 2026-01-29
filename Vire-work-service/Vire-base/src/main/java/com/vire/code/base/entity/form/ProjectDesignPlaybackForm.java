package com.vire.code.base.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ProjectDesignPlaybackForm {

    @ApiModelProperty(value = "试验设计ID")
    private List<Long> designIdList;

    @ApiModelProperty(value = "试验方案批次ID")
    private List<String> batchIdList;
}
