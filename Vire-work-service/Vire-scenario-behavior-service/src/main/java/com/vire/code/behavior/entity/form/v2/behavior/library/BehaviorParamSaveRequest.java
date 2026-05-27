package com.vire.code.behavior.entity.form.v2.behavior.library;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为库参数表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-06 17:03:34
 */
@Data
@ApiModel(value = "BehaviorLibraryParamSaveRequest", description = "行为库参数表创建请求")
public class BehaviorParamSaveRequest {

    @ApiModelProperty(value = "显示字段")
    private String label;

    @ApiModelProperty(value = "参数名称")
    private String paramName;

    @ApiModelProperty(value = "参数类型")
    private String paramType;

    @ApiModelProperty(value = "参数值")
    private String paramValue;

    @ApiModelProperty(value = "参数单位")
    private String paramUnit;

    @ApiModelProperty(value = "是否可编辑")
    private String isEditable;

    @ApiModelProperty(value = "校验条件")
    private String validate;

    @ApiModelProperty(value = "排序")
    private Integer sort;
}
