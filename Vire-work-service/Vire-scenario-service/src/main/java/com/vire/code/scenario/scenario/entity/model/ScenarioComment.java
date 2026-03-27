package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定评论实体类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-27 09:28:56
 */
@Data
@TableName("SXD_SCENARIO_COMMENT")
@ApiModel(value = "ScenarioComment", description = "想定评论实体类")
public class ScenarioComment {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 评论内容
     */
    @ApiModelProperty("评论内容")
    @TableField("CONTENT")
    private String content;

    /**
     * 评论用户ID
     */
    @ApiModelProperty("评论用户ID")
    @TableField("USER_ID")
    private Long userId;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

}
