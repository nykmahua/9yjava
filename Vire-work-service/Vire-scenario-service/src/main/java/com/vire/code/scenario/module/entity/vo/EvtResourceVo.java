package com.vire.code.scenario.module.entity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.ToString;

import java.util.Date;
@ToString
public class EvtResourceVo {
    //自增主键
    private String id;
    //创建时间
    private Date createTime;
    //创建人id
    private String createUserId;
    //文件id
    private String fileId;
    //上传的文件名
    private String fileName;
    //文件大小
    private String fileSize;
    //文件后缀
    private String fileSuffix;
    //备注
    private String remake;
    //远程文件位置
    private String remoteFileLocal;
    //文件别名
    private String alias;
    //文件全名， 包含后缀
    private String fullName;
    //更新时间
    private Date updateTime;
    //桶结构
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

    public String getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(String createUserId) {
        this.createUserId = createUserId;
    }

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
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
}
