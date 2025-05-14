package com.vire.code.behavior.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@ApiModel(value ="推送入参")
public class ScenarioPushXtParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("创建人")
    private String  creator;

    @ApiModelProperty("想定map")
    private Map<String,String> map;
}
