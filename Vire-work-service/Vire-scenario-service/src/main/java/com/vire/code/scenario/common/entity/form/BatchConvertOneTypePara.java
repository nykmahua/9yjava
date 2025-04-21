package com.vire.code.scenario.common.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/1/6 15:46
 */
@Data
public class BatchConvertOneTypePara {

    @ApiModelProperty(value = "单位类型", notes = "枚举类型", required = true)
    @NotBlank(message = "单位类型不能为空")
    private String unitType;

    @ApiModelProperty(value = "原始值和单位", notes = "使用空格分隔", required = true)
    @NotBlank(message = "单位类型不能为空")
    private String srcUnitValue;

    @ApiModelProperty(value = "目标单位", notes = "目标单位", required = true)
    private List<String> tgtUnitList = new ArrayList<>();

}
