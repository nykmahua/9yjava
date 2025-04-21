package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 10:53
 */
@ApiModel(value = "模型元数据实体")
@Data
public class ModelMetaInfoVo {

    /**
     * 模型名称
     */
    @ApiModelProperty(value = "模型名称")
    private String module;

    /**
     * 军标
     */
    @ApiModelProperty(value = "军标")
    private String symbol;

    /**
     * 三维模型ID
     */
    @ApiModelProperty(value = "三维模型ID")
    private Long threeResourceId;

    /**
     * 偏转角度
     */
    @ApiModelProperty(value = "偏转角度")
    private Integer adjustAngle;

    /**
     * 图片资源
     */
    @ApiModelProperty(value = "图片资源ID")
    private Long imageResourceId;

    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String described;
}
