package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.scenario.scenario.enums.SimulationMetricsType;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 15:39
 */
@Data
public class SimulationMetricsVo {
    private Long id;
    private Long scenarioId;
    private String startupTxt;
    private Long designId;
    private SimulationMetricsType type;
    private Long metricsId;
}
