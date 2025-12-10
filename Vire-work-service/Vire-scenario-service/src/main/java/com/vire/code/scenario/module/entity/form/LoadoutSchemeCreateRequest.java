package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 挂载方案创建请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-12-10 14:18:37
 */
@Data
@ApiModel(value = "LoadoutSchemeCreateRequest", description = "挂载方案创建请求")
public class LoadoutSchemeCreateRequest {

    /**
     * 方案名称
     */
    @ApiModelProperty(value = "方案名称", required = true)
    private String name;

    /**
     * 平台类型
     */
    @ApiModelProperty(value = "平台类型", required = true)
    private String platformType;

    /**
     * 模型库ID
     */
    @ApiModelProperty(value = "模型库ID", required = true)
    private Long libraryId;

}
