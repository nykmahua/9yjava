package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/25 8:19
 */
@Data
public class ParaModuleDetailWithRandomIdVo extends ParaModuleJsonVo {

    @ApiModelProperty(value = "随机ID，用于后续操作使用")
    private String randomId;
}
