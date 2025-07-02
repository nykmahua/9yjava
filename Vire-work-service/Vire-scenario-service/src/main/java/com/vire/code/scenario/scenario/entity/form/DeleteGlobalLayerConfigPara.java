package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;


@ApiModel(value = "删除全局图层配置请求")
@Data
public class DeleteGlobalLayerConfigPara {
    @ApiModelProperty(value = "配置id列表", required = true)
    @NotEmpty(message = "配置id列表不能为空")
    private List<Long> ids;
}
