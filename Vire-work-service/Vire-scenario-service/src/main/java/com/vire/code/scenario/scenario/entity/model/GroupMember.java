package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 组成员
 * @author luohuanran@vire.cn
 * @date 2025/2/26 15:38
 */
@Data
@TableName(value = "SXD_GROUP_MEMBER")
public class GroupMember {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "USER_ID")
    private Long userId;

    @TableField(value = "GROUP_ID")
    private Long groupId;

}
