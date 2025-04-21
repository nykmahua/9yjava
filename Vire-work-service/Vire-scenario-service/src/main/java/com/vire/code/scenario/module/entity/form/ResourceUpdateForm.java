package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/23 13:48
 */
@ApiModel(value = "三维模型资源更新实体")
@Data
public class ResourceUpdateForm {

    @ApiModelProperty(value = "资源ID")
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;

    @ApiModelProperty(value = "缩放比例, 两位小数")
    @Max(value = 1, message = "超出最大缩放比例")
    private BigDecimal scale;

    @ApiModelProperty(value = "偏航角")
    @Min(value = -180, message = "偏航角范围-180~180")
    @Max(value = 180, message = "偏航角范围-180~180")
    private Number azi;

    @ApiModelProperty(value = "俯仰角")
    @Min(value = -180, message = "俯仰角范围-180~180")
    @Max(value = 180, message = "俯仰角范围-180~180")
    private Number pitch;

    @ApiModelProperty(value = "滚转角")
    @Min(value = -180, message = "滚转角范围-180~180")
    @Max(value = 180, message = "滚转角范围-180~180")
    private Number roll;

    @ApiModelProperty(value = "X, 两位小数")
    private BigDecimal x;

    @ApiModelProperty(value = "Y, 两位小数")
    private BigDecimal y;

    @ApiModelProperty(value = "Z, 两位小数")
    private BigDecimal z;

    @ApiModelProperty(value = "调整角度")
    private Integer adjustAngle;

    public BigDecimal getScaling() {
        if (Objects.nonNull(scale)) {
            scale = scale.setScale(2, RoundingMode.HALF_UP);
        }
        return scale;
    }

    public BigDecimal getX() {
        if (Objects.nonNull(x)) {
            x = x.setScale(2, RoundingMode.HALF_UP);
        }
        return x;
    }

    public BigDecimal getY() {
        if (Objects.nonNull(y)) {
            y = y.setScale(2, RoundingMode.HALF_UP);
        }
        return y;
    }

    public BigDecimal getZ() {
        if (Objects.nonNull(z)) {
            z = z.setScale(2, RoundingMode.HALF_UP);
        }
        return z;
    }
}
