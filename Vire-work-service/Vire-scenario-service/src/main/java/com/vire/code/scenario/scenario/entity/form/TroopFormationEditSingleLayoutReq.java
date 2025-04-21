package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/10 15:52
 */
@Data
public class TroopFormationEditSingleLayoutReq {
    @ApiModelProperty("布局id")
    private Long layoutId;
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
    @ApiModelProperty("网格位置-高度，上")
    private Integer z;

}
