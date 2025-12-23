package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/30 14:28
 */
@Data
public class ScenarioPlatformSearchForm {
    @ApiModelProperty("阵营")
    private String side;
    @ApiModelProperty("搜索关键字")
    private String searchKey;

    private Long scenarioId;
}
