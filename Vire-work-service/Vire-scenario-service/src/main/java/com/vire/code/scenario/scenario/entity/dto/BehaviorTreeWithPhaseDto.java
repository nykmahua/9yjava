package com.vire.code.scenario.scenario.entity.dto;


import com.vire.code.scenario.scenario.entity.vo.BehaviorTreeWithPhaseVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel(value = "带起止时间的行为树信息")
@Data
public class BehaviorTreeWithPhaseDto {
    private List<BehaviorTreeWithPhaseVo> platBehaviorTree;
    private String platName;
}
