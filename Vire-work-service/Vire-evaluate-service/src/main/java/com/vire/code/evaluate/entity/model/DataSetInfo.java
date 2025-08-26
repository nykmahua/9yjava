package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 数据集信息实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Data
@TableName("ee_data_set_info")
public class DataSetInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 想定ID，可为空
     */
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 开始时间
     */
    @TableField("BEGIN_TIME")
    private LocalDateTime beginTime;

    /**
     * 结束时间
     */
    @TableField("END_TIME")
    private LocalDateTime endTime;

    /**
     * 数据源 0仿真 1外部
     */
    @TableField("DATA_SOURCE")
    private Integer dataSource;


    /**
     * 数据集名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 数据集名称
     */
    @TableField("TASK_NAME")
    private String taskName;

}
