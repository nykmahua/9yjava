package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 组件内部总线表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-19 17:29:21
 */
@Data
@TableName("MM_PLAT_COMPONENT_INTERNAL_LINK")
@ApiModel(value = "PlatComponentInternalLink", description = "组件内部总线表实体类")
public class PlatComponentInternalLink {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 平台类型ID
     */
    @ApiModelProperty("平台类型ID")
    @TableField("PLAT_TYPE_ID")
    private Long platTypeId;

    /**
     * 组件ID
     */
    @ApiModelProperty("组件ID")
    @TableField("COMPONENT_ID")
    private Long componentId;

    /**
     * 内链组件ID
     */
    @ApiModelProperty("内链组件ID")
    @TableField("INTERNAL_LINK_COMPONENT_ID")
    private Long internalLinkComponentId;

    /**
     * 内链组件名称
     */
    @ApiModelProperty(value = "内链组件名称")
    @TableField("INTERNAL_LINK_COMPONENT_NAME")
    private String internalLinkComponentName;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField("CREATE_TIME")
    private LocalDateTime createTime;

}
