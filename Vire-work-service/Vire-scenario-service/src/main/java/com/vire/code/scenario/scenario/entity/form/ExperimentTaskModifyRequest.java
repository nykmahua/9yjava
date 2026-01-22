package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 想定实验任务修改请求
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-01-20 10:59:18
 */
@Data
@ApiModel(value = "ExperimentTaskModifyRequest", description = "想定实验任务修改请求")
public class ExperimentTaskModifyRequest {

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 描述
     */
    @ApiModelProperty(value = "描述", required = false)
    private String description;

    /**
     * 任务设计
     * */
    @ApiModelProperty(value = "任务设计", required = true)
    private List<ExperimentTaskDesignCreateRequest> designs;

}
