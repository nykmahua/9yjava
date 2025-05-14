package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 17:12
 */
@Data
public class SimpleSetCreateFreePara {
    @ApiModelProperty("方案id")
    @NotNull(message = "方案id不能为空")
    private Long designId;

    @ApiModelProperty("样本集名称")
    @NotBlank(message = "样本集名称不能为空")
    private String dataSetName;

    @ApiModelProperty("水平值")
    @NotNull(message = "水平值不能为空")
    private Integer count;

    @ApiModelProperty("预览数据")
    private boolean preview = false;

    @ApiModelProperty("样本集")
    private List<Map<String, Object>> values;
}
