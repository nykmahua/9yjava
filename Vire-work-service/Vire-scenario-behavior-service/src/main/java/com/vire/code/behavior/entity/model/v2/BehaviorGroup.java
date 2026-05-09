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
 * 行为组实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BEHAVIOR_GROUP")
@ApiModel(value = "BehaviorGroup", description = "行为组实体类")
public class BehaviorGroup extends BaseEntity {


    /**
     * 行为组名称
     */
    @ApiModelProperty("行为组名称")
    @TableField("NAME")
    private String name;

    @ApiModelProperty(value = "唯一ID")
    @TableField("UNIQUE_ID")
    private String uniqueId;

}
