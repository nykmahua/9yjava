package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定评论Vo类
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-03-27 09:28:56
 */
@Data
@ApiModel(value = "ScenarioCommentVo", description = "想定评论Vo类")
public class ScenarioCommentVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 评论内容
     */
    @ApiModelProperty("评论内容")
    private String content;

    /**
     * 评论用户ID
     */
    @ApiModelProperty("评论用户ID")
    private Long userId;

    /**
     * 评论用户名称
     */
    private String userName;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

}
