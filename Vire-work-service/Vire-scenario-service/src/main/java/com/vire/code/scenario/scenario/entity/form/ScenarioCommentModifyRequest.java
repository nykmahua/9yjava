package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * <p>
 * 想定评论修改请求
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-03-27 09:28:56
 */
@Data
@ApiModel(value = "ScenarioCommentModifyRequest", description = "想定评论修改请求")
public class ScenarioCommentModifyRequest {

    /**
     * 评论内容
     */
    @ApiModelProperty(value = "评论内容", required = false)
    @NotBlank(message = "评论内容不可为空")
    @Size(max = 2000, message = "评论最多2000字")
    private String content;

}
