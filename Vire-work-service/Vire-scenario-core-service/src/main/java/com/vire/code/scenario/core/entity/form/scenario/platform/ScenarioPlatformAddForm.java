package com.vire.code.scenario.core.entity.form.scenario.platform;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.serializer.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "拖动添加平台", description = "拖动添加平台")
public class ScenarioPlatformAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "想定id", required = true)
    @NotNull(message = "想定id不能为空")
    private Long scenarioId;

    /**
     * 平台名称(后台生成)
     */
    @ApiModelProperty(value = "平台名称(后台生成)", required = false)
    private String name;

    /**
     * 阵营
     */
    @ApiModelProperty(value = "阵营", required = false)
    private String side;

    /**
     * 类型
     */
    @ApiModelProperty(value = "类型", required = false)
    @NotBlank(message = "平台类型不能为空")
    private String platType;

    /**
     * 朝向角
     */
    @ApiModelProperty(value = "朝向角", required = false)
    private BigDecimal heading;

    @ApiModelProperty(value = "朝向角单位")
    private String headingUnit;

    @ApiModelProperty(value = "滚转角")
    private BigDecimal roll;

    @ApiModelProperty(value = "滚转角单位")
    private String rollUnit;

    @ApiModelProperty(value = "俯仰角")
    private BigDecimal pitch;

    @ApiModelProperty(value = "俯仰角单位")
    private String pitchUnit;

    /**
     * 经度
     */
    @ApiModelProperty(value = "经度", required = false)
    @JSONField(serializeUsing = ToStringSerializer.class)
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度", required = false)
    @JSONField(serializeUsing = ToStringSerializer.class)
    private BigDecimal latitude;

    /**
     * 海拔
     */
    @ApiModelProperty(value = "海拔", required = false)
    @JSONField(serializeUsing = ToStringSerializer.class)
    private BigDecimal altitude;

    @ApiModelProperty(value = "高度单位")
    private String altitudeUnit;

    /**
     * 高度参考
     */
    @ApiModelProperty(value = "高度参考", required = false)
    private String altitudeReference;

    @ApiModelProperty(value = "平台类型ID")
    private Long platformTypeId;

}
