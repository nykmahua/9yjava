package com.vire.code.base.entity.vo;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class ProjectDesignPlaybackVO {

    private Map<Long, ExperimentDesignVo> experimentDesignMap = new HashMap<>();

    private Map<String, Integer> replayFileMap = new HashMap<>();
}
