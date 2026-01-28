package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UrlQueryRequest {

    @ApiModelProperty(value = "文件ID列表")
    private List<Long> fileIds;

}
