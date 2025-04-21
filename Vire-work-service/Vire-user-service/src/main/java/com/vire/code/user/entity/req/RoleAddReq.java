package com.vire.code.user.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.*;
import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/26 17:15
 */
@ApiModel(value = "角色添加请求信息")
public class RoleAddReq {

    @ApiModelProperty(value = "角色名称")
    @NotBlank(message = "角色名不能为空")
    private String name;

    @ApiModelProperty(value = "权限等级, [1一级权限, 2二级权限, 3三级权限]")
    @NotNull(message = "权限等级不能为空")
    @Min(value = 1, message = "权限等级错误")
    @Max(value = 3, message = "权限等级错误")
    private Integer permissionLevel = 1;

    @ApiModelProperty(value = "描述")
    @NotBlank(message = "描述不能为空")
    private String remark;

    @ApiModelProperty(value = "权限列表")
//    @NotEmpty(message = "权限列表不能为空")
    private List<Long> permissionIds;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(List<Long> permissionIds) {
        this.permissionIds = permissionIds;
    }

    public Integer getPermissionLevel() {
        return permissionLevel;
    }

    public void setPermissionLevel(Integer permissionLevel) {
        this.permissionLevel = permissionLevel;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
