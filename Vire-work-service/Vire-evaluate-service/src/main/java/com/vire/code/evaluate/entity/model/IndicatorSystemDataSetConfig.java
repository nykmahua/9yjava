package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 指标-数据集配置实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@Data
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
     * 任务名称
     */
    @TableField("TASK_NAME")
    private String taskName;

}
