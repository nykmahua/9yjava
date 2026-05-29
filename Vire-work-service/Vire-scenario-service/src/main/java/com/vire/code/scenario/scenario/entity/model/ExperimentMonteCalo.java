package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 实验设计蒙特卡洛参数实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-28 10:21:06
 */
@Data
@TableName(value = "SXD_EXPERIMENT_MONTE_CALO",autoResultMap = true)
@ApiModel(value = "ExperimentMonteCalo", description = "实验设计蒙特卡洛参数实体类")
public class ExperimentMonteCalo{

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 实验设计ID
     */
    @ApiModelProperty("实验设计ID")
    @TableField("DESIGN_ID")
    private Long designId;


    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;


    /**
     * 是否蒙特卡洛
     */
    @ApiModelProperty("是否蒙特卡洛;0:否；1：是；")
    @TableField("IS_MONTE_CARLO")
    private Integer isMonteCarlo;


    /**
     * 起始轮次
     */
    @ApiModelProperty("起始轮次")
    @TableField("INITIAL_RUN_NUMBER")
    private Integer initialRunNumber;


    /**
     * 结束轮次
     */
    @ApiModelProperty("结束轮次")
    @TableField("FINAL_RUN_NUMBER")
    private Integer finalRunNumber;


    /**
     * 轮次步长
     */
    @ApiModelProperty("轮次步长")
    @TableField("RUN_NUMBER_INCREMENT")
    private Integer runNumberIncrement;


    /**
     * 随机种子类型
     */
    @ApiModelProperty("随机种子类型")
    @TableField("RANDOM_SEED_TYPE")
    private Integer randomSeedType;


    /**
     * 自动生成种子序列值
     */
    @ApiModelProperty("自动生成种子序列值")
    @TableField("RANDOM_SEED_GENERATOR")
    private Integer randomSeedGenerator;


    /**
     * 固定随机种子
     */
    @ApiModelProperty("固定随机种子")
    @TableField("RANDOM_SEED")
    private Integer randomSeed;


    /**
     * 种子列表
     */
    @ApiModelProperty("种子列表")
    @TableField(value = "RANDOM_SEEDS",typeHandler = JacksonTypeHandler.class)
    private List<Integer> randomSeeds;

}
