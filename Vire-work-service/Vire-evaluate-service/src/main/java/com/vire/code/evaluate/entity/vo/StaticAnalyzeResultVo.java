package com.vire.code.evaluate.entity.vo;

import com.fasterxml.jackson.annotation.JsonRawValue;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.sql.Timestamp;

/**
 * 静态分析结果
 *
 * @author limeijin@vire.cn
 * @since 2024/8/8 16:30
 */
@ApiModel("静态分析结果")
public class StaticAnalyzeResultVo {
    private Integer id;
    @ApiModelProperty("执行耗时")
    private Long analyzeCostTime;

    @ApiModelProperty("分析用户id")
    private String analyzeUserId;
    @ApiModelProperty("分析用户名称")
    private String analyzeUserName;
    @ApiModelProperty("记录创建时间")
    private Timestamp createTime;

    /**
     * 分析结果，json数据
     */
    @ApiModelProperty("分析结果，json数据")
    @JsonRawValue
    private String result;

    public Integer getId() {
        return id;
    }

    public StaticAnalyzeResultVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public Long getAnalyzeCostTime() {
        return analyzeCostTime;
    }

    public StaticAnalyzeResultVo setAnalyzeCostTime(Long analyzeCostTime) {
        this.analyzeCostTime = analyzeCostTime;
        return this;
    }

    public String getAnalyzeUserId() {
        return analyzeUserId;
    }

    public StaticAnalyzeResultVo setAnalyzeUserId(String analyzeUserId) {
        this.analyzeUserId = analyzeUserId;
        return this;
    }

    public String getAnalyzeUserName() {
        return analyzeUserName;
    }

    public StaticAnalyzeResultVo setAnalyzeUserName(String analyzeUserName) {
        this.analyzeUserName = analyzeUserName;
        return this;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public StaticAnalyzeResultVo setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
        return this;
    }

    public String getResult() {
        return result;
    }

    public StaticAnalyzeResultVo setResult(String result) {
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
