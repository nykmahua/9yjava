package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "K3S_BEHAVIOR_MODEL")
public class K3SBehaviorModel {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "BEHAVIOR_GROUP_NAME")
    private String behaviorGroupName;

    @TableField(value = "BEHAVIOR_NAME")
    private String behaviorName;

    @TableField(value = "PARENT_ID")
    private String parentId;

    @TableField(value = "FILE_JSON")
    private String fileJson;

    @TableField(value = "BEHAVIOR_JSON")
    private String behaviorJson;

    @TableField(value = "FILE_NAME")
    private String fileName;

    @TableField(value = "BEHAVIOR_ANALYSIS")
    private String behaviorAnalysis;

    @TableField(value = "BEHAVIOR_DESC")
    private String behaviorDesc;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBehaviorGroupName() {
        return behaviorGroupName;
    }

    public void setBehaviorGroupName(String behaviorGroupName) {
        this.behaviorGroupName = behaviorGroupName;
    }

    public String getBehaviorName() {
        return behaviorName;
    }

    public void setBehaviorName(String behaviorName) {
        this.behaviorName = behaviorName;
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

    public String getBehaviorJson() {
        return behaviorJson;
    }

    public void setBehaviorJson(String behaviorJson) {
        this.behaviorJson = behaviorJson;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getBehaviorAnalysis() {
        return behaviorAnalysis;
    }

    public void setBehaviorAnalysis(String behaviorAnalysis) {
        this.behaviorAnalysis = behaviorAnalysis;
    }

    public String getBehaviorDesc() {
        return behaviorDesc;
    }

    public void setBehaviorDesc(String behaviorDesc) {
        this.behaviorDesc = behaviorDesc;
    }
}
