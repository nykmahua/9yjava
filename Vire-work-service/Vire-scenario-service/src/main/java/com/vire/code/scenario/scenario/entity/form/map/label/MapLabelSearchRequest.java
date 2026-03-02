package com.vire.code.scenario.scenario.entity.form.map.label;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 地图标注表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-02 09:55:24
 */
@Data
@ApiModel(value = "MapLabelSearchRequest", description = "地图标注表查询请求")
public class MapLabelSearchRequest {

    @ApiModelProperty(value = "想定编辑ID")
    private String scenarioEditId;

    @ApiModelProperty(value = "搜索条件")
    private String keyword;
}
