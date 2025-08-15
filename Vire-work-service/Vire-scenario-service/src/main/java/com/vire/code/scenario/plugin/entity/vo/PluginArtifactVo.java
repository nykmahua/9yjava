package com.vire.code.scenario.plugin.entity.vo;

import com.vire.code.scenario.version.entity.vo.VersionVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PluginArtifactVo {

    @ApiModelProperty(value = "插件制品ID")
    private Long id;

    @ApiModelProperty(value = "插件唯一ID")
    private String pluginId;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "封面地址")
    private String coverUrl;

    @ApiModelProperty(value = "版本ID")
    private Long versionId;

    @ApiModelProperty(value = "标签")
    private List<String> tags;

    @ApiModelProperty(value = "下载量")
    private int downloads;

    @ApiModelProperty(value = "评分")
    private int ratings;

    @ApiModelProperty(value = "评分用户数")
    private int ratingsUserCount;

    @ApiModelProperty
    private List<VersionVo> versions;

}
