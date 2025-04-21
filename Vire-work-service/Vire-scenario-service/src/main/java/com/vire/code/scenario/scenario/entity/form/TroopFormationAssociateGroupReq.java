package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 关联编组
 *
 * @author limeijin@vire.cn
 * @since 2024/12/4 10:12
 */
@Data
@Getter
public class TroopFormationAssociateGroupReq {
    @ApiModelProperty("父id")
    @NotNull(message = "parentRelationId不能为空")
    private Long parentRelationId;

    @ApiModelProperty("关联的关系id")
    @NotNull(message = "targetRelationId不能为空")
    private Long targetRelationId;

    @ApiModelProperty("数量")
    @NotNull(message = "quantity不能为空")
    @Min(value = 1, message = "quantity必须大于0")
    private Integer quantity = 1;

    @ApiModelProperty("是否链接到编组,默认为true")
    private boolean link = true;

}
