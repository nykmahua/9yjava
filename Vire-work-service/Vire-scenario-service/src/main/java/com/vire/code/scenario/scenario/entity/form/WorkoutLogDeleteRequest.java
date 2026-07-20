package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 训练记录删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-18 15:57:59
 */
@Data
@ApiModel(value = "WorkoutLogDeleteRequest", description = "训练记录删除请求")
public class WorkoutLogDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
