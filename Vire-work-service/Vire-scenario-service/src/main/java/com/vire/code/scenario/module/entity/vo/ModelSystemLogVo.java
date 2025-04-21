package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDateTime;

/**
 * <p>
 * VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-04-16 15:16:39
 */
@ApiModel(value = "ModelSystemLogVo", description = "")
public class ModelSystemLogVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    /**
     * 创建人员
     */
    @ApiModelProperty("创建人员")
    private String createdBy;

    /**
     * 更新人员
     */
    @ApiModelProperty("更新人员")
    private String updatedBy;


    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public ModelSystemLogVo setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public ModelSystemLogVo setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ModelSystemLogVo setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ModelSystemLogVo setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    private String logType;

    private String content;

    public Long getId() {
        return id;
    }

    public ModelSystemLogVo setId(Long id) {
        this.id = id;
        return this;
    }

    public String getLogType() {
        return logType;
    }

    public ModelSystemLogVo setLogType(String logType) {
        this.logType = logType;
        return this;
    }

    public String getContent() {
        return content;
    }

    public ModelSystemLogVo setContent(String content) {
        this.content = content;
        return this;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("id", id)
                .append("createdTime", createdTime)
                .append("updatedTime", updatedTime)
                .append("createdBy", createdBy)
                .append("updatedBy", updatedBy)
                .append("logType", logType)
                .append("content", content)
                .toString();
    }
}
