package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 防战模型数据
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Data
@TableName("ee_evaluation_data")
public class EvaluationData {

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 仿真模型数据项ID
     */
    @TableField("EVALUATION_DATA_ID")
    private Integer evaluationDataId;

    /**
     * 时间
     */
    @TableField("TIME")
    private Double time;

    /**
     * 数据信息
     */
    @TableField("DATA")
    private Double data;

}
