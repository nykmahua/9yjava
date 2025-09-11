package com.vire.code.scenario.experiment.entity.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class ExpFactorVo {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "宏")
    private String macro;

    @ApiModelProperty(value = "设计方法")
    private String designMethod;

    @ApiModelProperty(value = "最小值")
    private double minValue;

    @ApiModelProperty(value = "最大值")
    private double maxValue;

    @ApiModelProperty(value = "均值")
    private double avgValue;

    @ApiModelProperty(value = "方差")
    private double variance;

    @ApiModelProperty(value = "水平数")
    private int numberOfLevel;

    @ApiModelProperty(value = "关联参数")
    private ExpParamVo param;

}