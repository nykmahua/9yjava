package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.scenario.scenario.entity.model.Scenario;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "想定TAG统计VO")
public class ScenarioTagStatisticsVO {

    @ApiModelProperty(value = "统计数据")
    private List<ScenarioTagStatisticsInfoVO> scenarioTagStatistics;

    @ApiModelProperty(value = "TAG想定Map")
    private Map<String,List<ScenarioListInfoVo>> tagScenarioMap;

    @ApiModelProperty(value = "总想定数")
    private Long scenarioTotal;

    @ApiModelProperty(value = "占比最高TAG")
    private BigDecimal tagMaxRatio;

    @ApiModelProperty(value = "本月新增")
    private BigDecimal currentMonthCreatedRatio;

    @ApiModelProperty(value = "标签总数")
    private Long total;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ScenarioTagStatisticsInfoVO {
        @ApiModelProperty(value = "TAG名称")
        private String tagName;

        @ApiModelProperty(value = "数量")
        private Long scenarioNum;

        @ApiModelProperty(value = "占比")
        private BigDecimal ratio;
    }
}
