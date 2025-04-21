package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liaojc
 * @date 2024/8/28 17:42
 */
@Data
@ApiModel(value = "想定组信息")
public class GroupListInfoVo {

    @ApiModelProperty(value = "想定组ID")
    private Long id;

    @ApiModelProperty(value = "项目名称")
    private String name;

    @ApiModelProperty(value = "项目描述")
    private String remark;

    @ApiModelProperty(value = "项目包含的想定场景数量")
    private Integer count = 0;

    @ApiModelProperty(value = "是否案例库")
    private Integer isCase;

    @ApiModelProperty(value = "项目的拥有者ID")
    private Long userId;

    @ApiModelProperty(value = "是否项目的拥有者, 1是, 0否")
    private Integer owner;

    @ApiModelProperty(value = "项目拥有者的名称")
    private String ownerName;

}
