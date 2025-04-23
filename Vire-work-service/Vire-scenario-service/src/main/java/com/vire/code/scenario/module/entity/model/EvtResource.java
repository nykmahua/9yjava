package com.vire.code.scenario.module.entity.model;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.Valid;
import java.util.Date;

/**
 * evt文件表实体类
 */
@TableName(value = "MODEL_EVT_RESOURCE_LIBRARY")
public class EvtResource {

    //自增主键
    @TableId(value = "ID" ,type = IdType.AUTO)
    private String id;
    //创建时间
    @TableField("CREATE_TIME")
    private Date createTime;
    //创建人id
    @TableField("CREATE_USER_ID")
    private String createUserId;
    //文件id
    @TableField("FILE_ID")
    private String fileId;
    //上传的文件名
    @TableField("FILE_NAME")
    private String fileName;
    //文件大小
    @TableField("FILE_SIZE")
    private String fileSize;
    //文件后缀
    @TableField("FILE_SUFFIX")
    private String fileSuffix;
    //备注
    @TableField("REMAKE")
    private String remake;
    //远程文件位置
    @TableField("REMOTE_FILE_LOCAL")
    private String remoteFileLocal;

    //文件别名
    @TableField("ALIAS")
    private String alias;

    //文件全名， 包含后缀
    @TableField("FULL_NAME")
    private String fullName;

    //更新时间
    @TableField("UPDATE_TIME")
    private Date updateTime;

    //桶结构
    @TableField("BUCKET")
    private String bucket;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(String createUserId) {
        this.createUserId = createUserId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getRemake() {
        return remake;
    }

    public void setRemake(String remake) {
        this.remake = remake;
    }

    public String getRemoteFileLocal() {
        return remoteFileLocal;
    }

    public void setRemoteFileLocal(String remoteFileLocal) {
        this.remoteFileLocal = remoteFileLocal;
    }

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public String getFileSuffix() {
        return fileSuffix;
    }

    public void setFileSuffix(String fileSuffix) {
        this.fileSuffix = fileSuffix;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
