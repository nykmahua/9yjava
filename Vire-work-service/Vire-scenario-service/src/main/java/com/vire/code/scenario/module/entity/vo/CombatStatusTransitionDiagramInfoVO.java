package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CombatStatusTransitionDiagramInfoVO {

    @ApiModelProperty(value = "想定编辑ID")
    private String scenarioEditId;

    @ApiModelProperty(value = "作战状态转换")
    private List<CombatStatusTransitionDiagramVO> combatStatusTransitionDiagramList;
}
