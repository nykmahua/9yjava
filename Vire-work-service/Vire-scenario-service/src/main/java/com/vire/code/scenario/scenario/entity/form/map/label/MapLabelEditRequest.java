package com.vire.code.scenario.scenario.entity.form.map.label;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 地图标注表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-02 09:55:24
 */
@Data
@ApiModel(value = "MapLabelEditRequest", description = "地图标注表修改请求")
public class MapLabelEditRequest {

    @ApiModelProperty(value = "想定编辑ID",required = true)
    @NotBlank(message = "想定编辑ID不能为空")
    private String scenarioEditId;

    @ApiModelProperty(value = "ID")
    @NotBlank(message = "ID不能为空")
    private String id;

    @ApiModelProperty(value = "名称",required = true)
    @NotBlank(message = "标注名称不能为空")
    private String name;

    @ApiModelProperty(value = "概述")
    private String description;

    @ApiModelProperty(value = "点位集",required = true)
    @NotBlank(message = "点位集不能为空")
    private String pointSet;
}
