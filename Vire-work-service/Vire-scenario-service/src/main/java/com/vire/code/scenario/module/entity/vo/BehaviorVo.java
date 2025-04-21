package com.vire.code.scenario.module.entity.vo;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 行为模型详情
 * @author luohuanran@vire.cn
 * @date 2024/11/27 14:33
 */
@Data
public class BehaviorVo {
    private Long id;
    @ApiModelProperty(value = "处理器你组件ID")
    private Long processorId;

    @ApiModelProperty(value = "处理器组件名称")
    private String processorName;

    @ApiModelProperty(value = "行为模型树")
    private List<JSONObject> trees;
}
