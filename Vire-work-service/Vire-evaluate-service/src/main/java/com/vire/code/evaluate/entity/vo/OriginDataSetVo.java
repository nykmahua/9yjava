package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 原始数据集Vo类
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "OriginDataSetVo", description = "原始数据集Vo类")
public class OriginDataSetVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

}
