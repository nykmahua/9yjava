package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 指标-评估数据关联实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@TableName("ee_indicator_data_relation")
public class IndicatorDataRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 指标节点ID
     */
    @TableField("INDICATOR_NODE_ID")
    private Integer indicatorNodeId;


    /**
     * 评估数据ID, EE_EVALUATE_DATA_INFO的ID
     */
    @TableField("DATA_ID")
    private Integer dataId;

    /**
     * 指标体系-数据集配置ID
     */
    @TableField("CONFIG_ID")
    private Integer configId;

    public Integer getIndicatorNodeId() {
        return indicatorNodeId;
    }

    public IndicatorDataRelation setIndicatorNodeId(Integer indicatorNodeId) {
        this.indicatorNodeId = indicatorNodeId;
        return this;
    }

    public Integer getDataId() {
        return dataId;
    }

    public IndicatorDataRelation setDataId(Integer dataId) {
        this.dataId = dataId;
        return this;
    }


    public Integer getConfigId() {
        return configId;
    }

    public IndicatorDataRelation setConfigId(Integer configId) {
        this.configId = configId;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorDataRelation{" +
                "indicatorNodeId=" + indicatorNodeId +
                ", dataId=" + dataId +
                ", configId=" + configId +
                '}';
    }
}
