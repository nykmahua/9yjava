package com.vire.code.scenario.version.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VersionVo {

    @ApiModelProperty(value = "版本ID")
    private long id;

    @ApiModelProperty(value = "版本号")
    private String versionNumber;

    @ApiModelProperty(value = "更新日志")
    private String changeLog;

    @ApiModelProperty(value = "发布者")
    private String publisher;

    @ApiModelProperty(value = "制品文件大小(KB)")
    private long artifactSize;

    @ApiModelProperty(value = "发布时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime publishTime;

    @ApiModelProperty(value = "当前版本")
    private boolean currentVersion;

    @ApiModelProperty(value = "最新版本")
    private boolean latestVersion;

}
