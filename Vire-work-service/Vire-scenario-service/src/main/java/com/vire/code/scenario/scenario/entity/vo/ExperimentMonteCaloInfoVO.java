package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

import java.util.List;

/**
 * <p>
 * 实验设计蒙特卡洛参数InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-28 10:21:06
 */
@Data
@ApiModel(value = "ExperimentMonteCaloInfoVO", description = "实验设计蒙特卡洛参数InfoVO")
public class ExperimentMonteCaloInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 实验设计ID
     */
    @ApiModelProperty("实验设计ID")
    private Long designId;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 是否蒙特卡洛
     */
    @ApiModelProperty("是否蒙特卡洛")
    private Boolean isMonteCarlo;

    /**
     * 起始轮次
     */
    @ApiModelProperty("起始轮次")
    private Integer initialRunNumber;

    /**
     * 结束轮次
     */
    @ApiModelProperty("结束轮次")
    private Integer finalRunNumber;

    /**
     * 轮次步长
     */
    @ApiModelProperty("轮次步长")
    private Integer runNumberIncrement;

    /**
     * 随机种子类型
     */
    @ApiModelProperty("随机种子类型")
    private Integer randomSeedType;

    /**
     * 自动生成种子序列值
     */
    @ApiModelProperty("自动生成种子序列值")
    private Integer randomSeedGenerator;

    /**
     * 固定随机种子
     */
    @ApiModelProperty("固定随机种子")
    private Integer randomSeed;

    /**
     * 种子列表
     */
    @ApiModelProperty("种子列表")
    private List<Integer> randomSeeds;

}
