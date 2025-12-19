package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 指挥链表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-17 15:01:36
 */
@Data
@ApiModel(value = "ChainCommandCreateRequest", description = "指挥链表创建请求")
public class ChainCommandCreateRequest {

    /**
     * 指挥链名称
     */
    @ApiModelProperty(value = "指挥链名称", required = false)
    private String chainName;

    /**
     * 指挥官
     */
    @ApiModelProperty(value = "指挥官", required = false)
    private String commander;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    /**
     * 逻辑删除
     */
    @ApiModelProperty(value = "逻辑删除", required = false)
    private String isDelete;

}
