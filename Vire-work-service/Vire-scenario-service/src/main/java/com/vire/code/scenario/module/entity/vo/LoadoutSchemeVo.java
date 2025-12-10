package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

/**
 * <p>
 * 挂载方案Vo类
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-12-10 14:18:37
 */
@Data
@ApiModel(value = "LoadoutSchemeVo", description = "挂载方案Vo类")
public class LoadoutSchemeVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 方案名称
     */
    @ApiModelProperty("方案名称")
    private String name;

}
