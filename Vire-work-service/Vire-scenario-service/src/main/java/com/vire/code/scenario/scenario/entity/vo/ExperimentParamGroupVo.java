package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/7 16:02
 */
@Data
public class ExperimentParamGroupVo {
    @ApiModelProperty("分组名称")
    private String groupName;
    @ApiModelProperty("分组类型")
    private String groupType;
}
