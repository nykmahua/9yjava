package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.ToString;

import java.util.Date;

//事件解析内容表
@ToString
@TableName("EVT_PARES_CONTENT")
public class EvtParesContent {

    //自增主键
    @TableId(value = "ID",type = IdType.AUTO)
    private String id;
    //时间文件列表id
    @TableField("EVT_ID")
    private String evtId;
    //用户id
    @TableField("CREATE_USER_ID")
    private String createUserId;
    //1-首行2-带标头的行3-不带标头的行
    @TableField("LEVE")
    private String status;
    //事件时间
    @TableField("TIME")
    private String time;
    //交互
    @TableField("INTERACTOR")
    private String interactor;
    //平台
    @TableField("PLAT_FORM")
    private String platform;
    //rows文本的key
    @TableField("ROW_KEY")
    private String rowKey;

    //创建时间
    @TableField("CREATE_TIME")
    private Date createTime;
    //修改时间
    @TableField("UPDATE_TIME")
    private Date updateTime;

    //每个事件每行发生的事
    @TableField("EVT_ROWS")
    private String evtRows;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEvtId() {
        return evtId;
    }

    public void setEvtId(String evtId) {
        this.evtId = evtId;
    }

    public String getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(String createUserId) {
        this.createUserId = createUserId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getInteractor() {
        return interactor;
    }

    public void setInteractor(String interactor) {
        this.interactor = interactor;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getRowKey() {
        return rowKey;
    }

    public void setRowKey(String rowKey) {
        this.rowKey = rowKey;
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

    public String getEvtRows() {
        return evtRows;
    }

    public void setEvtRows(String evtRows) {
        this.evtRows = evtRows;
    }
}
