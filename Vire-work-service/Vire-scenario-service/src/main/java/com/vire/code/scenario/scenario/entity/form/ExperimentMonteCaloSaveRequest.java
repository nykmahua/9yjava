package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 实验设计蒙特卡洛参数创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-28 10:21:06
 */
@Data
@ApiModel(value = "ExperimentMonteCaloSaveRequest", description = "实验设计蒙特卡洛参数创建请求")
public class ExperimentMonteCaloSaveRequest {

    @ApiModelProperty(value = "想定编辑ID",required = true)
    private String scenarioEditId;

    @ApiModelProperty(value = "实验设计ID", required = true)
    private Long designId;

    @ApiModelProperty(value = "想定ID", required = true)
    private Long scenarioId;

    @ApiModelProperty(value = "是否蒙特卡洛", required = true)
    private Boolean isMonteCarlo;

    @ApiModelProperty(value = "起始轮次", required = false)
    private Integer initialRunNumber;

    @ApiModelProperty(value = "结束轮次", required = false)
    private Integer finalRunNumber;

    @ApiModelProperty(value = "轮次步长", required = false)
    private Integer runNumberIncrement;

    @ApiModelProperty(value = "随机种子类型", required = false)
    private Integer randomSeedType;

    @ApiModelProperty(value = "自动生成种子序列值", required = false)
    private Integer randomSeedGenerator;

    @ApiModelProperty(value = "固定随机种子", required = false)
    private Integer randomSeed;

    @ApiModelProperty(value = "种子列表", required = false)
    private List<Integer> randomSeeds;

}
