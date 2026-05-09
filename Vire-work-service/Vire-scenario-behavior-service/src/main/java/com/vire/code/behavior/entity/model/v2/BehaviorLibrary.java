package com.vire.code.behavior.entity.model.v2;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 行为库实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "BEHAVIOR_LIBRARY",autoResultMap = true)
@ApiModel(value = "BehaviorLibrary", description = "行为库实体类")
public class BehaviorLibrary extends BaseEntity {


    /**
     * 行为名称
     */
    @ApiModelProperty("行为名称")
    @TableField("BEHAVIOR_NAME")
    private String behaviorName;


    /**
     * 行为类型
     */
    @ApiModelProperty("行为类型")
    @TableField("BEHAVIOR_TYPE")
    private String behaviorType;


    /**
     * 标签
     */
    @ApiModelProperty("标签")
    @TableField(value = "TAGS")
    private String tags;

    /**
     * 行为组ID
     */
    @ApiModelProperty("行为组ID")
    @TableField("GROUP_ID")
    private Long groupId;

    @ApiModelProperty(value = "其余脚本")
    @TableField("OTHER_SCRIPT")
    private String otherScript;

    @ApiModelProperty(value = "完整路径")
    @TableField("FULL_PATH")
    private String fullPath;

    @ApiModelProperty(value = "唯一ID")
    @TableField("UNIQUE_ID")
    private String uniqueId;

}
