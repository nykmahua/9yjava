package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/1 11:43
 */
@Data
public class ScenarioListByIdsPara {
    @NotEmpty
    @ApiModelProperty("想定id")
    private List<Long> ids = new ArrayList<>();
}
