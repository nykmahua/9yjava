package com.vire.code.scenario.scenario.entity.vo;

import lombok.Data;

import java.util.List;

@Data
public class LcForceModelHandleVo {

    private String scoutType;

    private String scoutName;

    private List<LcForceModelInfoVo> modelInfoList;
}
