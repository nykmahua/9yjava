package com.vire.code.scenario.module.entity.vo;

import com.vire.code.scenario.module.entity.model.json.Unit;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UnitTypeVo {

    @ApiModelProperty("主键")
    private long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "显示名称")
    private String displayName;

    @ApiModelProperty(value = "精度", hidden = true)
    private Integer precision;

    @ApiModelProperty("单位列表")
    private List<Unit> units;

}
