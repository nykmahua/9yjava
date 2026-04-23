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

    @ApiModelProperty(value = "用户当前评分")
    private List<UserRatingVo> userRatings;

    @ApiModelProperty(value = "作者名称")
    private String authorName;

    @ApiModelProperty(value = "是否激活")
    private Boolean activated;

    @ApiModelProperty(value = "浏览次数")
    private long viewCount;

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

    @ApiModelProperty(value = "想定图片")
    private String scenarioImage;

    @ApiModelProperty(value = "图片访问地址")
    private List<String> imagePath;

}
