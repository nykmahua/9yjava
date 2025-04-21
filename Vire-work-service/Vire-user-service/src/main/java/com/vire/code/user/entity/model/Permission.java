package com.vire.code.user.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/26 18:24
 */
@TableName(value = "U_PERMISSION")
public class Permission {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "PARENT_ID")
    private Long parentId;

    @TableField(value = "PARENT_PATH")
    private String parentPath;

    /**
     * 权限分类, 1组, 2叶子节点
     * @author tangfh
     * @date 2024/8/26 18:28
     * @param null
     * @return
     */
    @TableField(value = "TYPE")
    private Integer type;

    @TableField(value = "CODE")
    private String code;

    @TableField(value = "NAME")
    private String name;

    @TableField(value = "LEVEL")
    private Integer level;

    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(value = "UPDATE_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(value = "REMARK")
    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getParentPath() {
        return parentPath;
    }

    public void setParentPath(String parentPath) {
        this.parentPath = parentPath;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
