package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 路网数据 VO 实体类
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-07-22 09:43:41
 */
@Data
@ApiModel(value = "路网数据Vo对象", description = "路网数据")
public class ModelRouteNetworkVo {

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

    /**
     * 文件ID
     */
    @ApiModelProperty("文件ID")
    private Long fileId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

}
