package com.vire.code.scenario.module.entity.form.model.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 模型库版本表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-13 15:39:09
 */
@Data
@ApiModel(value = "ModelVersionSearchRequest", description = "模型库版本表查询请求")
public class ModelVersionSearchRequest {

    @ApiModelProperty(value = "模型库ID")
    private Long libraryId;
}
