package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 数据集信息 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@Data
@ApiModel(value = "数据集信息Vo对象", description = "数据集信息")
public class DataSetInfoVo {

    private Integer id;

    /**
     * 想定ID，可为空
     */
    @ApiModelProperty("想定ID，可为空")
    private Long scenarioId;

    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    private LocalDateTime beginTime;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;

    /**
     * 数据源 0仿真 1外部
     */
    @ApiModelProperty("DATA_SOURCE")
    private Integer dataSource;

    /**
     * 数据集名称
     */
    @ApiModelProperty("NAME")
    private String name;

}
