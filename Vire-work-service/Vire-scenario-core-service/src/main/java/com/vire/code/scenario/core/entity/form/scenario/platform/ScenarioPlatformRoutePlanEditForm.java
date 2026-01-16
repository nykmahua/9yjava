package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ScenarioPlatformRoutePlanEditForm {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

    @ApiModelProperty(value = "经度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "路径")
    private List<RoutePlan> routePlans;

    @Data
    public static class RoutePlan {

        @ApiModelProperty(value = "路径ID")
        private Long id;

        @ApiModelProperty(value = "经度")
        private BigDecimal longitude;

        @ApiModelProperty(value = "纬度")
        private BigDecimal latitude;

    }
}
