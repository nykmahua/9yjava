package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "K3S_NAVIGATION_MODEL")
public class K3SNavigationModel {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "NAVIGATION_GROUP_NAME")
    private String navigationGroupName;

    @TableField(value = "NAVIGATION_NAME")
    private String navigationName;

    @TableField(value = "PARENT_ID")
    private String parentId;

    @TableField(value = "FILE_JSON")
    private String fileJson;

    @TableField(value = "NAVIGATION_JSON")
    private String navigationJson;

    @TableField(value = "FILE_NAME")
    private String fileName;

    @TableField(value = "NAVIGATION_ANALYSIS")
    private String navigationAnalysis;

    @TableField(value = "NAVIGATION_DESC")
    private String navigationDesc;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNavigationGroupName() {
        return navigationGroupName;
    }

    public void setNavigationGroupName(String navigationGroupName) {
        this.navigationGroupName = navigationGroupName;
    }

    public String getNavigationName() {
        return navigationName;
    }

    public void setNavigationName(String navigationName) {
        this.navigationName = navigationName;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getFileJson() {
        return fileJson;
    }

    public void setFileJson(String fileJson) {
        this.fileJson = fileJson;
    }

    public String getNavigationJson() {
        return navigationJson;
    }

    public void setNavigationJson(String navigationJson) {
        this.navigationJson = navigationJson;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getNavigationAnalysis() {
        return navigationAnalysis;
    }

    public void setNavigationAnalysis(String navigationAnalysis) {
        this.navigationAnalysis = navigationAnalysis;
    }

    public String getNavigationDesc() {
        return navigationDesc;
    }

    public void setNavigationDesc(String navigationDesc) {
        this.navigationDesc = navigationDesc;
    }
}
