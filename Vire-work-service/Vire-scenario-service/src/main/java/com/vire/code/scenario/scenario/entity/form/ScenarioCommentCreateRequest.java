package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * <p>
 * 想定评论创建请求
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-03-27 09:28:56
 */
@Data
@ApiModel(value = "ScenarioCommentCreateRequest", description = "想定评论创建请求")
public class ScenarioCommentCreateRequest {

    /**
     * 评论内容
     */
    @ApiModelProperty(value = "评论内容", required = true)
    @NotBlank(message = "评论内容不可为空")
    @Size(max = 2000, message = "评论最多2000字")
    private String content;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = true)
    @NotNull
    private Long scenarioId;

}
