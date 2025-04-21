package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:08
 */
@ApiModel(value = "回放文件来源信息")
public class ReplayRecordSourceInfoVo {

    @ApiModelProperty(value = "来源ID, 想定或案例")
    private String sourceId;

    @ApiModelProperty(value = "来源名称")
    private String name;

    @ApiModelProperty(value = "该来源下的回放文件数量")
    private Integer count;

    public String getSourceId() {
        return sourceId;
    }

    public ReplayRecordSourceInfoVo setSourceId(String sourceId) {
        this.sourceId = sourceId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ReplayRecordSourceInfoVo setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getCount() {
        return count;
    }

    public ReplayRecordSourceInfoVo setCount(Integer count) {
        this.count = count;
        return this;
    }
}
