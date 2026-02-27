package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vire
 * @since 2024-03-20 13:46:01
 */
@Data
@ApiModel(value = "平台类型列表", description = "")
public class PlatformTypeVo {
    private String parentPath;
    @ApiModelProperty("分类,海陆空天地")
    @JsonAlias({"SpatialDomain", "spatialDomain"})
    private String spatialDomain;
    @ApiModelProperty("平台类型名称")
    private String name;

    @ApiModelProperty("描述")
    private String described;
    @ApiModelProperty("国别")
    private String state;

    @ApiModelProperty(value = "军标")
    private String symbol;

    @ApiModelProperty(value = "偏转角度")
    private Integer adjustAngle;

    @ApiModelProperty("icon图标")
    private String icon;

    @ApiModelProperty("阵营")
    private String side;

    @JsonIgnore
    private boolean weapon;

    @ApiModelProperty("封面文件id")
    private Long imageResourceId;

    @ApiModelProperty("3维模型文件id")
    private Long threeResourceId;

    @ApiModelProperty("子级")
    private List<PlatformTypeVo> children = new ArrayList<>();

    // 添加子节点
    public void addChild(PlatformTypeVo child) {
        children.add(child);
    }
}
