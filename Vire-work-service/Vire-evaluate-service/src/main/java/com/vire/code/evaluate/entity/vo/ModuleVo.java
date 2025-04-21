package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 模型Vo
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/23 16:18
 */
@Data
public class ModuleVo {
    @ApiModelProperty("平台名称")
    private String platformName;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("模型路径")
    private String modulePath;

}
