package com.vire.code.behavior.entity.model.v2;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 行为库参数表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-06 17:03:34
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BEHAVIOR_PARAM")
@ApiModel(value = "BehaviorParam", description = "行为参数表实体类")
public class BehaviorParam extends BaseEntity {

    /**
     * 业务 ID
     */
    @TableField("BUSINESS_ID")
    private Long businessId;

    /**
     * 业务类型
     */
    @TableField("BUSINESS_TYPE")
    private String businessType;

    /**
     * 显示名称
     */
    @TableField("LABEL")
    private String label;

    /**
     * 参数名称
     */
    @TableField("PARAM_NAME")
    private String paramName;

    /**
     * 参数类型
     */
    @TableField("PARAM_TYPE")
    private String paramType;

    /**
     * 参数值
     */
    @TableField("PARAM_VALUE")
    private String paramValue;

    /**
     * 参数单位
     */
    @TableField("PARAM_UNIT")
    private String paramUnit;


    /**
     * 是否可编辑
     */
    @ApiModelProperty("是否可编辑;0:可编辑;1:不可编辑")
    @TableField("IS_EDITABLE")
    private String isEditable;


    /**
     * 校验条件
     */
    @ApiModelProperty("校验条件")
    @TableField("VALIDATE")
    private String validate;

    @ApiModelProperty(value = "排序")
    @TableField("SORT")
    private Integer sort;

    @ApiModelProperty(value = "备注")
    @TableField("REMARK")
    private String remark;

}
