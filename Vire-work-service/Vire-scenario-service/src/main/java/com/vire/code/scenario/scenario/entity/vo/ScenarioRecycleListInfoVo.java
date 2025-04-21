package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/29 14:10
 */
@ApiModel(value = "想定场景回收站查询信息")
public class ScenarioRecycleListInfoVo {

    @ApiModelProperty(value = "想定场景ID")
    private Long id;

    @ApiModelProperty(value = "想定场景名称")
    private String scenarioName;

    @ApiModelProperty(value = "项目名称")
    private String groupName;

    @ApiModelProperty(value = "删除时间")
    @JsonFormat(pattern = "yyyy/MM/dd", timezone = "GMT+8")
    private Date deletedTime;

    @ApiModelProperty(value = "作者名")
    private String authorName;

    @ApiModelProperty(value = "描述")
    private String remark;

    @ApiModelProperty(value = "封面URL")
    private String coverUrl;

    public String getScenarioName() {
        return scenarioName;
    }

    public ScenarioRecycleListInfoVo setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
        return this;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Date getDeletedTime() {
        return deletedTime;
    }

    public ScenarioRecycleListInfoVo setDeletedTime(Date deletedTime) {
        this.deletedTime = deletedTime;
        return this;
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

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }
}
