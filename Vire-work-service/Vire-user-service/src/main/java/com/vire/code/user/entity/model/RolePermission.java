package com.vire.code.user.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @author liaojc
 * @date 2024/8/26 17:51
 */
@TableName(value = "U_ROLE_PERMISSION")
public class RolePermission {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "ROLE_ID")
    private Long roleId;

    @TableField(value = "PERMISSION_ID")
    private Long permissionId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }
}
