package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为库参数表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-06 17:03:34
 */
@Data
@ApiModel(value = "BehaviorLibraryParamInfoVO", description = "行为库参数表InfoVO")
public class BehaviorParamInfoVO {

    @ApiModelProperty(value = "参数ID")
    private Long id;

    @ApiModelProperty(value = "业务ID")
    private Long businessId;

    private String businessType;

    @ApiModelProperty(value = "显示名称")
    private String label;

    @ApiModelProperty(value = "参数名称")
    private String paramName;

    @ApiModelProperty(value = "参数类型")
    private String paramType;

    @ApiModelProperty(value = "参数值")
    private String paramValue;

    @ApiModelProperty(value = "参数单位")
    private String paramUnit;

    @ApiModelProperty("是否可编辑")
    private String isEditable;

    @ApiModelProperty("校验条件")
    private String validate;

    @ApiModelProperty(value = "排序")
    private Integer sort = 1;
}
