package com.vire.code.scenario.scenario.entity.vo;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.vire.code.scenario.version.entity.vo.VersionVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/29 17:38
 */
@Data
@ApiModel(value = "想定列表信息")
public class ScenarioListInfoVo {

    @ApiModelProperty(value = "想定场景ID")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String scenarioName;

    private Long groupId;
    @ApiModelProperty(value = "项目名称")
    private String groupName;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy/MM/dd", timezone = "GMT+8")
    private LocalDateTime updatedTime;

    private Long authorId;
    @ApiModelProperty(value = "作者名")
    private String authorName;

    @ApiModelProperty(value = "描述")
    private String remark;

    @ApiModelProperty(value = "封面URL")
    private String coverUrl;

    @ApiModelProperty(value = "想定文件ID")
    private Long fileId;

    @ApiModelProperty(value = "启动文件json")
    @JsonRawValue
    private String startUpTxt;

    public String getStartUpTxt() {
        return JSONUtil.isTypeJSON(startUpTxt) ? startUpTxt : "[]";
    }

    @ApiModelProperty(value = "当前启动文件")
    private String usedStartTxt;

    @ApiModelProperty(value = "模型库ID")
    private Long libraryId;

    @ApiModelProperty(value = "标签信息")
    @JsonRawValue
    private String tags;

    @ApiModelProperty(value = "是否远程模型库")
    private Integer isRemote = 0;
    @ApiModelProperty(value = "远程模型库地址")
    private String remoteUri;
    @ApiModelProperty(value = "模型库的访问令牌")
    private String accessToken;
    @ApiModelProperty(value = "模型库的分支")
    private String branch;
    @ApiModelProperty(value = "模型库子目录，非必填")
    private String subDir;
    @ApiModelProperty(value = "模型库当前状态, 同步中 SYNCING / INIT 未同步中")
    private String status;

    public String getTags() {
        return JSONUtil.isTypeJSON(tags) ? tags : "[]";
    }

    @ApiModelProperty(value = "是否是案例，0：否，1：是")
    private Integer isCase;

    @ApiModelProperty(value = "下载量")
    private int downloads;

    @ApiModelProperty(value = "评分")
    private int ratings;

    @ApiModelProperty(value = "评分用户数")
    private int ratingsUserCount;

    @ApiModelProperty(value = "版本ID")
    private Long versionId;

    @ApiModelProperty(value = "版本")
    private VersionVo version;

    @ApiModelProperty(value = "序列号")
    private String serialNumber;

    @ApiModelProperty(value = "激活码")
    private String activationCode;

    @ApiModelProperty(value = "是否加密")
    private Boolean encrypted;

    @ApiModelProperty(value = "是否激活")
    private Boolean activated;

    @ApiModelProperty(value = "想定图片")
    private String scenarioImage;

    @ApiModelProperty(value = "图片访问地址")
    private List<String> imagePath;

    @ApiModelProperty(value = "场景来源")
    private String sceneSource;

    @ApiModelProperty(value = "回放次数")
    private Integer replayNumber = 0;

    @ApiModelProperty(value = "置顶标记 1=置顶")
    private Integer isTop = 0;

}
