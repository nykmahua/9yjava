package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/24 9:17
 */
@Data
public class EvaluationDataListVo {
    @ApiModelProperty("表头")
    private List<String> header;
    @ApiModelProperty()
    private List<List<String>> data;
}
