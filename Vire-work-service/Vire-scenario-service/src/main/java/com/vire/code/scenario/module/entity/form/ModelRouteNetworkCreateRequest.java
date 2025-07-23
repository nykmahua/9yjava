package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 路网数据 插入表单对象
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-07-22 09:43:41
 */
@Data
@ApiModel(value = "路网数据插入表单对象", description = "路网数据插入表单")
public class ModelRouteNetworkCreateRequest {

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 文件ID
     */
    @ApiModelProperty(value = "文件ID", required = false)
    private Long fileId;


}
