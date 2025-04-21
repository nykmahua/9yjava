package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 指标体系计算结果实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@TableName("ee_evaluation_record")
public class EvaluationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID",type = IdType.AUTO)
    private Integer id;

    /**
     * 记录时间戳
     */
    @TableField("RECORD_TIME")
    private LocalDateTime recordTime;

    /**
     * 指标体系配置ID
     */
    @TableField("CONFIG_ID")
    private Integer configId;

    /**
     * 0实时评估 1事后评估 2定时评估
     */
    @TableField("TYPE")
    private Integer type;


    /**
     * 评估用户id
     */
    @TableField("RUN_USER_ID")
    private String runUserId;

    /**
     * 评估用户名称
     */
    @TableField("RUN_USER_NAME")
    private String runUserName;

    public Integer getId() {
        return id;
    }

    public EvaluationRecord setId(Integer id) {
        this.id = id;
        return this;
    }

    public LocalDateTime getRecordTime() {
        return recordTime;
    }

    public EvaluationRecord setRecordTime(LocalDateTime recordTime) {
        this.recordTime = recordTime;
        return this;
    }

    public Integer getConfigId() {
        return configId;
    }

    public EvaluationRecord setConfigId(Integer configId) {
        this.configId = configId;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public EvaluationRecord setType(Integer type) {
        this.type = type;
        return this;
    }

    public String getRunUserId() {
        return runUserId;
    }

    public EvaluationRecord setRunUserId(String runUserId) {
        this.runUserId = runUserId;
        return this;
    }

    public String getRunUserName() {
        return runUserName;
    }

    public EvaluationRecord setRunUserName(String runUserName) {
        this.runUserName = runUserName;
        return this;
    }

    @Override
    public String toString() {
        return "EvaluationRecord{" +
                "id=" + id +
                ", recordTime=" + recordTime +
                ", configId=" + configId +
                ", type=" + type +
                ", runUserId=" + runUserId +
                ", runUserName=" + runUserName +
                '}';
    }
}
