package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/28 18:56
 */
public class RecentAccessScenarioListInfo {

    @ApiModelProperty(value = "想定id")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String scenarioName;
    @ApiModelProperty(value = "项目")
    private String groupName;
    @ApiModelProperty(value = "修改日期")
    @JsonFormat(pattern = "yyyy/MM/dd", timezone = "GMT+8")
    private Date updatedTime;
    private Long authorId;
    @ApiModelProperty(value = "作者")
    private String authorName;
    @ApiModelProperty(value = "描述")
    private String remark;

    @ApiModelProperty(value = "封面")
    private String coverUrl;

    public String getCoverUrl() {
        return coverUrl;
    }

    public RecentAccessScenarioListInfo setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
        return this;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public RecentAccessScenarioListInfo setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
        return this;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Date getUpdatedTime() {
        return updatedTime;
    }

    public RecentAccessScenarioListInfo setUpdatedTime(Date updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public RecentAccessScenarioListInfo setId(Long id) {
        this.id = id;
        return this;
    }
}
