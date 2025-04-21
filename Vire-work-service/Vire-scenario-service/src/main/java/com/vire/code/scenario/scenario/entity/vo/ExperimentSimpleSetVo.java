package com.vire.code.scenario.scenario.entity.vo;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonRawValue;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:22
 */
@Data
public class ExperimentSimpleSetVo {
    @ApiModelProperty("样本id")
    private Long id;
    @ApiModelProperty("方案id")
    private Long designId;
    @ApiModelProperty("设计方法")
    private String designMethod;
    @ApiModelProperty("设计方法参数")
    private String methodParams;
    @ApiModelProperty("样本数据")
    @JsonRawValue
    private String data = "{}";

    public String getData() {
        return JSONUtil.isTypeJSON(data) ? data : "{}";
    }
}
