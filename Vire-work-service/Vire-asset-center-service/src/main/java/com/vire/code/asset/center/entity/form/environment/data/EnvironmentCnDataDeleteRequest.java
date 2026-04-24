package com.vire.code.asset.center.entity.form.environment.data;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 环境数据删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-22 13:48:47
 */
@Data
@ApiModel(value = "EnvironmentCnDataDeleteRequest", description = "环境数据删除请求")
public class EnvironmentCnDataDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
