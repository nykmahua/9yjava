package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 仿真模型数据项信息
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Data
@TableName("ee_evaluation_data_info")
public class EvaluationDataInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID",type = IdType.AUTO)
    private Integer id;

    /**
     * 数据集ID
     */
    @TableField("DATA_SET_ID")
    private Integer dataSetId;

    /**
     * 平台/组件path
     */
    @TableField("MODULE_PATH")
    private String modulePath;


    /**
     * 0平台 1组件 2外部
     */
    @TableField("SOURCE_TYPE")
    private Integer sourceType;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 数据项ID
     */
    @TableField("DATA_ITEM_ID")
    private Integer dataItemId;

}
