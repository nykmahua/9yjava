package com.vire.code.scenario.elevation.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel("高程文件信息")
public class ElevationFileVO {

    @ApiModelProperty("高程文件ID")
    private Long id;

    @ApiModelProperty("上传文件名称")
    private String fileName;

    @ApiModelProperty("高程文件解压后的绝对路径")
    private String filePath;

    @JsonIgnore
    private String storagePath;

    @ApiModelProperty("是否已关联场景，0：未关联，1：已关联")
    private Integer associated;

    @ApiModelProperty("关联的场景ID")
    private Long scenarioId;

    @ApiModelProperty("关联的场景名称")
    private String scenarioName;

    @ApiModelProperty("关联场景列表")
    private List<ElevationScenarioInfoVO> scenarios = new ArrayList<>();

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("创建时间")
    private LocalDateTime createdTime;
}
