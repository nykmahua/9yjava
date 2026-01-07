package com.vire.code.scenario.core.entity.vo.scenario.scenario;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "想定详情VO")
public class ScenarioInfoVO {

    @ApiModelProperty(value = "想定ID")
    private Long id;

    @ApiModelProperty(value = "想定名称")
    private String scenarioName;

    @ApiModelProperty(value = "组ID")
    private String groupId;

    @ApiModelProperty(value = "文件ID")
    private Long fileId;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String createdTime;

    @ApiModelProperty(value = "当前使用想定版本ID")
    private Long versionId;

    @ApiModelProperty(value = "版本集合")
    List<VersionVO> versions;

    @ApiModelProperty(value = "启动文件")
    private String startUpFile;
}
