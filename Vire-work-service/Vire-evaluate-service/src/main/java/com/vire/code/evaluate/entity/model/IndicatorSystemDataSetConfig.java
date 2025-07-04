package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 指标-数据集配置实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@TableName("ee_indicator_system_data_set_config")
public class IndicatorSystemDataSetConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID",type = IdType.AUTO)
    private Integer id;

    /**
     * 数据集ID
     */
    @TableField("DATA_SET_ID")
    private Integer dataSetId;

    /**
     * 指标体系ID
     */
    @TableField("INDICATOR_SYSTEM_ID")
    private Integer indicatorSystemId;


    /**
     * 评估任务类型，0体系评估，1静态分析，2动态分析
     */
    @TableField("CONFIG_TYPE")
    private Integer configType;

    /**
     * 是否复制 0-否 1-是
     */
    @TableField("IS_COPY")
    private Integer isCopy;


    public Integer getId() {
        return id;
    }

    public IndicatorSystemDataSetConfig setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getDataSetId() {
        return dataSetId;
    }

    public IndicatorSystemDataSetConfig setDataSetId(Integer dataSetId) {
        this.dataSetId = dataSetId;
        return this;
    }

    public Integer getIndicatorSystemId() {
        return indicatorSystemId;
    }

    public IndicatorSystemDataSetConfig setIndicatorSystemId(Integer indicatorSystemId) {
        this.indicatorSystemId = indicatorSystemId;
        return this;
    }

    public Integer getConfigType() {
        return configType;
    }

    public IndicatorSystemDataSetConfig setConfigType(Integer configType) {
        this.configType = configType;
        return this;
    }

    public Integer getIsCopy() {
        return isCopy;
    }

    public IndicatorSystemDataSetConfig setIsCopy(Integer isCopy) {
        this.isCopy = isCopy;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemDataSetConfig{" +
                "id=" + id +
                ", dataSetId=" + dataSetId +
                ", indicatorSystemId=" + indicatorSystemId +
                ", configType=" + configType +
                '}';
    }
}
