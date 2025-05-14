package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.enums.experiment.ResponseSurfaceDesignType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 10:43
 */
@Data
public class SimpleSetResponseSurfacePara {
    @ApiModelProperty("方案id")
    @NotNull(message = "方案id不能为空")
    private Long designId;

    @ApiModelProperty("样本集名称")
    @NotBlank(message = "样本集名称不能为空")
    private String dataSetName;

    @ApiModelProperty("预览数据")
    private boolean preview = false;

    @Valid
    @ApiModelProperty("CCD设计参数")
    private CentralCompositeParams ccdParams;
    @Valid
    @ApiModelProperty("Box设计参数")
    private BoxParams boxParams;

    @Data
    public static class CentralCompositeParams {
        @ApiModelProperty(hidden = true)
        private final String designMethod = ResponseSurfaceDesignType.CENTRAL_COMPOSITE.name();

        @ApiModelProperty("中心点数量")
        @Min(value = 0, message = "中心点数量不能小于0")
        private int centerPoints;

        @ApiModelProperty("alpha值")
        private double alpha;
    }

    @Data
    public static class BoxParams {
        @ApiModelProperty(hidden = true)
        private final String designMethod = ResponseSurfaceDesignType.BOX_BEHNKEN.name();
        @ApiModelProperty("中心点数量")
        @NotNull(message = "中心点数量不能为空")
        @Min(value = 1, message = "中心点数量不能小于1")
        private Integer centerPoints;
    }
}
