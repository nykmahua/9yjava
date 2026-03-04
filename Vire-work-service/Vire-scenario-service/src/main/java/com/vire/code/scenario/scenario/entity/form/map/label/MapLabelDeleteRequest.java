package com.vire.code.scenario.scenario.entity.form.map.label;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 地图标注表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-02 09:55:24
 */
@Data
@ApiModel(value = "MapLabelDeleteRequest", description = "地图标注表删除请求")
public class MapLabelDeleteRequest {

    @ApiModelProperty(value = "想定编辑ID")
    @NotBlank(message = "想定编辑ID")
    private String scenarioEditId;

    @ApiModelProperty(value = "ID",required = true)
    @NotBlank(message = "ID不能为空")
    private String id;
}
