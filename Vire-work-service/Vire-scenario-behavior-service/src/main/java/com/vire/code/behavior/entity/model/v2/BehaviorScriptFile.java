package com.vire.code.behavior.entity.model.v2;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-12 10:24:53
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BEHAVIOR_SCRIPT_FILE")
@ApiModel(value = "BehaviorScriptFile", description = "行为树脚本文件表(未被引用的脚本)实体类")
public class BehaviorScriptFile extends BaseEntity {

    @ApiModelProperty("文件名称")
    @TableField("NAME")
    private String name;

    @ApiModelProperty("是否目录(0:是;1:否)")
    @TableField("DIRECTION")
    private String direction;

    @ApiModelProperty("脚本")
    @TableField("SCRIPT")
    private String script;

    @ApiModelProperty("业务ID")
    @TableField("BUSINESS_ID")
    private Long businessId;

    @ApiModelProperty(value = "业务类型")
    @TableField("BUSINESS_TYPE")
    private String businessType;

    @ApiModelProperty("排序")
    @TableField("SORT")
    private Integer sort;

    @ApiModelProperty(value = "父级ID")
    @TableField("PARENT_ID")
    private Long parentId;

    @ApiModelProperty(value = "行为ID")
    @TableField("BEHAVIOR_ID")
    private Long behaviorId;

}
