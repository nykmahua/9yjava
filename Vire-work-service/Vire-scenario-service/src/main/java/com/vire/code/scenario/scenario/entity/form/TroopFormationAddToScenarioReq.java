package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/11 16:07
 */
@Data
public class TroopFormationAddToScenarioReq {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "编组id", required = true)
    @NotNull(message = "relationId不能为空")
    private Long relationId;

    @ApiModelProperty(value = "编组后缀编号", required = true)
    @NotBlank(message = "编组后缀编号不能为空")
    private String namePrefix;

    @ApiModelProperty(value = "编组编号")
    @NotNull(message = "前缀名称不能为空")
    private Integer nameNumber;

    @ApiModelProperty(value = "朝向角", required = true)
    @NotNull(message = "朝向角不能为空")
    @Range(min = -360, max = 360, message = "朝向角范围-360到360 deg")
    private BigDecimal heading;

    @ApiModelProperty("阵营")
    private String side;

    @ApiModelProperty(value = "经度", required = true)
    @NotNull(message = "longitude不能为空")
    @Range(min = -180, max = 180, message = "经度范围为-180到180")
    private BigDecimal longitude;

    @ApiModelProperty(value = "纬度", required = true)
    @NotNull(message = "latitude不能为空")
    @Range(min = -90, max = 90, message = "纬度范围为-90到90")
    private BigDecimal latitude;

    @ApiModelProperty(value = "高度，单位 m", required = true)
    @NotNull(message = "altitude不能为空")
    private BigDecimal altitude;

    @ApiModelProperty("指挥官下标  不添加指挥官")
    private Integer chainIndex;

}
