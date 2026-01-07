package com.vire.code.scenario.core.entity.form.scenario.force;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
public class ScenarioForceCompositionAddForm {

    @ApiModelProperty("想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty("名称")
    @NotBlank(message = "名称不能为空")
    private String name;

    @ApiModelProperty("阵营")
    @NotBlank(message = "阵营不能为空")
    private String side;

    @ApiModelProperty("是否基础设施")
    @NotBlank(message = "是否基础设施不能为空")
    private String isInfrastructure;

    @ApiModelProperty("父ID")
    private Long parentId;

    @ApiModelProperty("类型(0：编组；1：平台)")
    @NotBlank(message = "类型不能为空")
    private String type;

    @ApiModelProperty("平台类型ID")
    private Long platformTypeId;

    @ApiModelProperty(value = "添加装备数量")
    private Integer platformTypeNumber;

    @ApiModelProperty(value = "分类名称")
    private String categoryName;
}
