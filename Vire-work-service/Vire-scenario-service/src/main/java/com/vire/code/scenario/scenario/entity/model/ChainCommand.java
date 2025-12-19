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
 * 指挥链表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
@Data
@TableName("SXD_CHAIN_COMMAND")
@ApiModel(value = "ChainCommand", description = "指挥链表实体类")
public class ChainCommand {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 指挥链名称
     */
    @ApiModelProperty("指挥链名称")
    @TableField("CHAIN_NAME")
    private String chainName;

    /**
     * 指挥官
     */
    @ApiModelProperty("指挥官")
    @TableField("COMMANDER")
    private String commander;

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
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    @TableField("IS_DELETE")
    private String isDelete;

}
