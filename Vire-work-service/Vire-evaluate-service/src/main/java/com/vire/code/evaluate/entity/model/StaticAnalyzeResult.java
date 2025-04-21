package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.sql.Timestamp;

/**
 * 静态分析结果
 *
 * @author limeijin@vire.cn
 * @since 2024/8/8 16:30
 */
@TableName("EE_STATIC_ANALYZE_RESULT")
public class StaticAnalyzeResult {
    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;
    /**
     * 执行耗时
     */
    @TableField("ANALYZE_COST_TIME")
    private Long analyzeCostTime;

    /**
     * 分析用户
     */
    @TableField("ANALYZE_USER_ID")
    private String analyzeUserId;
    @TableField("ANALYZE_USER_NAME")
    private String analyzeUserName;
    @TableField("CREATE_TIME")
    private Timestamp createTime;

    /**
     * 分析结果，json数据
     */
    @TableField("RESULT")
    private String result;

    public Integer getId() {
        return id;
    }

    public StaticAnalyzeResult setId(Integer id) {
        this.id = id;
        return this;
    }

    public Long getAnalyzeCostTime() {
        return analyzeCostTime;
    }

    public StaticAnalyzeResult setAnalyzeCostTime(Long analyzeCostTime) {
        this.analyzeCostTime = analyzeCostTime;
        return this;
    }

    public String getAnalyzeUserId() {
        return analyzeUserId;
    }

    public StaticAnalyzeResult setAnalyzeUserId(String analyzeUserId) {
        this.analyzeUserId = analyzeUserId;
        return this;
    }

    public String getAnalyzeUserName() {
        return analyzeUserName;
    }

    public StaticAnalyzeResult setAnalyzeUserName(String analyzeUserName) {
        this.analyzeUserName = analyzeUserName;
        return this;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public StaticAnalyzeResult setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
        return this;
    }

    public String getResult() {
        return result;
    }

    public StaticAnalyzeResult setResult(String result) {
        this.result = result;
        return this;
    }

    @Override
    public String toString() {
        return "StaticAnalyzeResult{" +
                "id=" + id +
                ", analyzeCostTime=" + analyzeCostTime +
                ", analyzeUserId='" + analyzeUserId + '\'' +
                ", analyzeUserName='" + analyzeUserName + '\'' +
                ", createTime=" + createTime +
                ", result='" + result + '\'' +
                '}';
    }
}
