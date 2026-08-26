package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vire.code.scenario.scenario.enums.TroopFormationLayoutEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/4 13:57
 */
@Data
public class TroopFormationAddTroopReq {
    @ApiModelProperty(value = "模型库id", required = true)
    @NotNull(message = "libraryId不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "父id", required = true)
    @NotNull(message = "parentRelationId不能为空")
    private Long parentRelationId;

    @ApiModelProperty(value = "编组类型", hidden = true)
    @JsonIgnore
    private TroopFormationTypeEnum type = TroopFormationTypeEnum.TROOP;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @NotBlank(message = "名称不能为空")
    @Length(max = 250, message = "名称最大长度为250字符")
    private String name;

    @ApiModelProperty("平台类型名称")
    @NotBlank(message = "平台类型名称不能为空")
    @Length(max = 200, message = "名称最大长度为200字符")
    private String platTypeName;

    /**
     * 数量
     */
    @ApiModelProperty("数量")
    @NotNull(message = "quantity不能为空")
    @Min(value = 1, message = "quantity必须大于0")
    private Integer quantity;
    /**
     * 是否为原点，后端设定，隐藏该值
     */
    @ApiModelProperty(value = "是否为原点", hidden = true)
    private Integer isOrigin;
    /**
     * 网格位置-水平方向，向右
     */
    @ApiModelProperty("网格位置-水平方向，向右(自由布局生效)")
    private Integer x;
    /**
     * 网格位置-垂直方向，向下
     */
    @ApiModelProperty("网格位置-垂直方向，向下(自由布局生效)")
    private Integer y;
    /**
     * 网格位置-高度，上
     */
    @ApiModelProperty("网格位置-高度，上(自由布局生效)")
    private Integer z;

    /**
     * 布局方式
     */
    @ApiModelProperty(value = "布局方式，默认水平方式", hidden = true)
    @JsonIgnore
    private TroopFormationLayoutEnum layoutMethod = TroopFormationLayoutEnum.HORIZONTAL;
    /**
     * 网格间距
     */
    @ApiModelProperty(value = "网格间距", example = "100 m, 10 km", hidden = true)
    @JsonIgnore
    private String gridSize = "0 m";

    private String engineClassificationType;

}
