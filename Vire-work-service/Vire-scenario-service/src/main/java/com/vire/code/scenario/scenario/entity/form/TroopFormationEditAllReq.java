package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.enums.TroopFormationLayoutEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/10 14:06
 */
@Data
public class TroopFormationEditAllReq {
    @ApiModelProperty(value = "节点id", required = true)
    @NotNull(message = "节点id不能为空")
    private Long relationId;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称")
    @Length(max = 50, message = "名称最大长度为50字符")
    @Pattern(regexp = "\\S+", message = "名称不能为空白")
    private String name;
    /**
     * 数量
     */
    @ApiModelProperty(value = "数量")
    @Min(value = 1, message = "quantity必须大于0")
    private Integer quantity;

    /**
     * 更改顺序
     */
    @ApiModelProperty(value = "更改顺序")
    @Min(value = 1, message = "orderNum必须大于0")
    private Integer orderNum;

    /**
     * 网格间距
     */
    @ApiModelProperty(value = "网格间距")
    @Pattern(regexp = "\\d+ k?m")
    private String gridSize = "0 m";


    /**
     * 布局方式
     */
    @ApiModelProperty(value = "布局方式，默认水平方式")
    private TroopFormationLayoutEnum layoutMethod;

    /**
     * 横向网格大小限制
     */
    @ApiModelProperty(value = "横向网格大小限制")
    @Min(1)
    private Integer gridXLimit;

    /**
     * 垂直网格大小限制
     */
    @ApiModelProperty(value = "垂直网格大小限制")
    @Min(1)
    private Integer gridYLimit;

    private Integer rows;
    private Integer cols;

}
