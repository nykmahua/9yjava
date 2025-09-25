package com.vire.code.scenario.module.entity.form;

import com.vire.code.scenario.module.entity.model.json.Unit;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UnitTypeCreateRequest {

    @ApiModelProperty(value = "名称", required = true)
    private String name;

    @ApiModelProperty(value = "显示名称", required = true)
    private String displayName;

    @ApiModelProperty(value = "精度", hidden = true)
    private Integer precision;

    @ApiModelProperty("单位列表")
    private List<Unit> units;

}
