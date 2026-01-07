package com.vire.code.scenario.core.feign.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 平台类型组件 VO
 */

@Data
public class PlatformTypeComponentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("平台类型ID")
    @JsonIgnore
    private Long platTypeId;

    @ApiModelProperty("组件ID")
    private Long componentId;

    @ApiModelProperty("WSF类型")
    private String type;

    @ApiModelProperty(value = "组件分类ID")
    private Long cmpCategoryId;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty(value = "父类型名称")
    private String parentName;

    @ApiModelProperty("显示名称")
    private String displayName;

    @ApiModelProperty(value = "平台组件参数")
    private List<PlatformTypeComponentParamVO> params;
}
