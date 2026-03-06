package com.vire.code.scenario.core.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 想定平台内部总线表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 18:08:33
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SCENARIO_PLATFORM_INTERNAL_LINK")
@ApiModel(value = "ScenarioPlatformInternalLink", description = "想定平台内部总线表实体类")
public class ScenarioPlatformInternalLink extends BaseEntity {


    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;


    /**
     * 版本ID
     */
    @ApiModelProperty("版本ID")
    @TableField("VERSION_ID")
    private Long versionId;


    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;


    /**
     * 组件ID
     */
    @ApiModelProperty("组件ID")
    @TableField("COMPONENT_ID")
    private Long componentId;

    /**
     * 组件名称
     */
    @ApiModelProperty(value = "组件名称")
    @TableField("COMPONENT_NAME")
    private String componentName;


    /**
     * 链接组件ID
     */
    @ApiModelProperty("链接组件ID")
    @TableField("LINK_COMPONENT_ID")
    private Long linkComponentId;


    /**
     * 链接组件名称
     */
    @ApiModelProperty("链接组件名称")
    @TableField("LINK_COMPONENT_NAME")
    private String linkComponentName;

}
