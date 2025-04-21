package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 评估任务配置保存对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "评估任务配置保存对象", description = "评估任务配置保存对象")
public class IndicatorSystemDataSetConfigSaveForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配置id
     */
    @ApiModelProperty(value = "id，id为空即新增")
    private Integer id;

    /**
     * 指标体系ID
     */
    @ApiModelProperty(value = "指标体系ID", required = true)
    @NotNull
    private Integer indicatorSystemId;

    /**
     * 评估任务类型，0体系评估，1静态分析，2动态分析
     */
    @ApiModelProperty(value = "评估任务类型，0体系评估，1静态分析，2动态分析", required = true)
    @NotNull
    private Integer configType;

//    /**
//     * 想定ID
//     */
//    @ApiModelProperty(value = "想定ID")
//    private Integer scenarioId;

    /**
     * 数据集ID
     */
    @ApiModelProperty(value = "数据集ID")
    private Integer dataSetId;

    /**
     * 数据来源,0仿真数据，1外部数据
     */
    @ApiModelProperty(value = "数据来源,0仿真数据，1外部数据")
    @NotNull
    @Range(min = 0, max = 1)
    private Integer dataSource;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemDataSetConfigSaveForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getIndicatorSystemId() {
        return indicatorSystemId;
    }

    public IndicatorSystemDataSetConfigSaveForm setIndicatorSystemId(Integer indicatorSystemId) {
        this.indicatorSystemId = indicatorSystemId;
        return this;
    }

    public Integer getConfigType() {
        return configType;
    }

    public IndicatorSystemDataSetConfigSaveForm setConfigType(Integer configType) {
        this.configType = configType;
        return this;
    }

    public Integer getDataSetId() {
        return dataSetId;
    }

    public IndicatorSystemDataSetConfigSaveForm setDataSetId(Integer dataSetId) {
        this.dataSetId = dataSetId;
        return this;
    }

    public Integer getDataSource() {
        return dataSource;
    }

    public IndicatorSystemDataSetConfigSaveForm setDataSource(Integer dataSource) {
        this.dataSource = dataSource;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemDataSetConfigSaveForm{" +
                "id=" + id +
                ", indicatorSystemId=" + indicatorSystemId +
                ", configType=" + configType +
                ", dataSetId=" + dataSetId +
                ", dataSource=" + dataSource +
                '}';
    }
}
