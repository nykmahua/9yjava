package com.vire.code.task.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/13 15:36
 */
@Data
public class SimpleSetTaskAddForm {
    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;
    @ApiModelProperty(value = "设计方案ID")
    @NotNull(message = "设计方案ID不能为空")
    private Long simpleSetId;
    @ApiModelProperty("指定需要运行的样本，未指定则全部")
    private int[] simpleIndexes;
    @ApiModelProperty("仿真时长")
    private String fzsc;
    @ApiModelProperty("指定仿真节点")
    private List<Long> nodeIds;
}
