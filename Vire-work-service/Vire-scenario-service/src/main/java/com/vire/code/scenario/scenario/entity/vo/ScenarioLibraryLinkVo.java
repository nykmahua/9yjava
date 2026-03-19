package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/23 16:51
 */
@Data
public class ScenarioLibraryLinkVo {
    @ApiModelProperty("想定id")
    private Long scenarioId;
    @ApiModelProperty("模型库id")
    private Long libraryId;
    @Deprecated
    @ApiModelProperty("模型库版本id")
    private Long libraryVersionId;
    @ApiModelProperty("想定中显示的文件夹名称")
    private String libraryPath;
}
