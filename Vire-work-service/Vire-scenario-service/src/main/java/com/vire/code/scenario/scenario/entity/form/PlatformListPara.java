package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/30 14:28
 */
@Data
public class PlatformListPara {
    @ApiModelProperty("阵营")
    private String side;
    @ApiModelProperty("搜索关键字")
    private String searchKey;
}
