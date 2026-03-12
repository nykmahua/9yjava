package com.vire.code.scenario.scenario.entity.vo;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.vire.code.entity.vo.BaseQueryVo;
import com.vire.code.scenario.version.entity.vo.VersionVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 仿真想定表 VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:00:56
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "仿真想定表Vo对象", description = "仿真想定表")
public class ScenarioVo extends BaseQueryVo {

    /**
     * 想定创建者
     */
    @ApiModelProperty(value = "想定创建者")
    private Long userId;

    /**
     * 所属组ID
     */
    @ApiModelProperty("所属组ID")
    private Long groupId;

    /**
     * 想定名称
     */
    @ApiModelProperty("想定名称")
    private String scenarioName;

    /**
     * 描述信息
     */
    @ApiModelProperty("描述信息")
    private String described;

    @TableField(value = "COVER_URL")
    private String coverUrl;

    /**
     * 正在使用的想定文件id
     */
    @TableField(value = "FILE_ID")
    private Long fileId;

    /**
     * 启动文件列表
     */
    @ApiModelProperty(value = "启动文件列表")
    @JsonRawValue
    private String startUpTxt;

    public String getStartUpTxt() {
        return JSONUtil.isTypeJSON(startUpTxt) ? startUpTxt : "[]";
    }

    /**
     * 正在使用的启动文件
     */
    @ApiModelProperty(value = "正在使用的启动文件")
    private String usedStartTxt;

    @ApiModelProperty("关联的模型库信息")
    private List<ScenarioLibraryLinkVo> linkLibraryList;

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

    @ApiModelProperty(value = "当前版本ID")
    private Long versionId;

    @ApiModelProperty(value = "版本")
    private List<VersionVo> versions;

    @ApiModelProperty(value = "下载量")
    private int downloads;

    @ApiModelProperty(value = "评分")
    private int ratings;

    @ApiModelProperty(value = "评分用户数")
    private int ratingsUserCount;

    @ApiModelProperty(value = "作者名称")
    private String authorName;

    @ApiModelProperty(value = "是否激活")
    private Boolean activated;

    public String getTags() {
        return JSONUtil.isTypeJSON(tags) ? tags : "[]";
    }

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Override
    public LocalDateTime getCreatedTime() {
        return super.getCreatedTime();
    }

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Override
    public LocalDateTime getUpdatedTime() {
        return super.getUpdatedTime();
    }

}
