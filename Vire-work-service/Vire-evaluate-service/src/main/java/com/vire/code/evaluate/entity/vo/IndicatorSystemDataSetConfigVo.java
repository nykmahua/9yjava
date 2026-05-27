package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 指标-数据集配置 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@Data
@ApiModel(value = "指标-数据集配置Vo对象", description = "指标-数据集配置")
public class IndicatorSystemDataSetConfigVo{


    /**
     * 配置
     */
    @ApiModelProperty(value = "id，id为空即新增")
    private Integer id;

    /**
     * 指标体系ID
     */
    @ApiModelProperty(value = "指标体系ID", required = true)
    private Integer indicatorSystemId;

    /**
     * 指标体系名称
     */
    @ApiModelProperty(value = "指标体系名称", required = true)
    private String indicatorSystemName;

    /**
     * 评估任务类型，0体系评估，1静态分析，2动态分析
     */
    @ApiModelProperty(value = "评估任务类型，0体系评估，1静态分析，2动态分析", required = true)
    private Integer configType;

    /**
     * 评估任务类型，0体系评估，1静态分析，2动态分析
     */
    @ApiModelProperty(value = "评估任务类型（中文）", required = true)
    private String configTypeName;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定名称")
    private String scenarioName;


    /**
     * 数据集名称
     */
    @ApiModelProperty(value = "数据集名称")
    private String dataSetName;

    /**
     * 数据集Id
     */
    @ApiModelProperty(value = "数据集Id")
    private Integer dataSetId;


    /**
     * 数据来源,0仿真数据，1外部数据
     */
    @ApiModelProperty(value = "数据来源,0仿真数据，1外部数据")
    private Integer dataSource;

    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    private String taskName;

    private List<DataItemInfoVo> dataItemList;

}
