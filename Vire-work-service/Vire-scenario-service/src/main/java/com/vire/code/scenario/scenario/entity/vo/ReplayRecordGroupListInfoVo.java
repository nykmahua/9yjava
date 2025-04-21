package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liaojc
 * @date 2024/8/28 17:42
 */
@Data
@ApiModel(value = "回放记录分组信息")
public class ReplayRecordGroupListInfoVo {

    @ApiModelProperty(value = "回放记录分组ID")
    private Long id;

    @ApiModelProperty(value = "回放记录分组名称")
    private String name;

    @ApiModelProperty(value = "回放记录分组描述")
    private String remark;

    @ApiModelProperty(value = "回放记录分组包含的回放记录数量")
    private Integer count = 0;
}
