/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.base.feign.entity.para;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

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

