package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/14 10:42
 */
@Data
@ApiModel("取消分配路径参数")
public class DeDistributeRoutePara {
    @NotNull(message = "想定id不能为空")
    private Long scenarioId;
    @NotNull(message = "平台名称不能为空")
    private String platformName;
    @NotNull(message = "路径名称不能为空")
    private String routeName;
}
