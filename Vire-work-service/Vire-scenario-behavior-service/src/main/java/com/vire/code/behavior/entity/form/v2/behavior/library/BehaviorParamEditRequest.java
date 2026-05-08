package com.vire.code.behavior.entity.form.v2.behavior.library;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为库参数表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-06 17:03:34
 */
@Data
@ApiModel(value = "BehaviorLibraryParamEditRequest", description = "行为库参数表修改请求")
public class BehaviorParamEditRequest {

    private Long id;

    private Long behaviorLibraryId;

    private String label;

    private String paramName;

    private String paramType;

    private String paramValue;

    private String paramUnit;

    @ApiModelProperty(value = "是否可编辑", required = false)
    private String isEditable;

    @ApiModelProperty(value = "校验条件", required = false)
    private String validate;

    private String isDelete;

}
