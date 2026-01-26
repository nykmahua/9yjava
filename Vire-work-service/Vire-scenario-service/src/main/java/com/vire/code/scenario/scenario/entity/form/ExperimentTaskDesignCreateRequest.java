package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 想定实验任务-设计创建请求
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-01-20 16:05:39
 */
@Data
@ApiModel(value = "ExperimentTaskDesignCreateRequest", description = "想定实验任务-设计创建请求")
public class ExperimentTaskDesignCreateRequest {

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    /**
     * 实验设计ID
     */
    @ApiModelProperty(value = "实验设计ID", required = false)
    private Long expDesignId;

    /**
     * 指定节点ID
     */
    @ApiModelProperty(value = "指定节点ID", required = false)
    private List<Long> nodeIds;

}
