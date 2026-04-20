package com.vire.code.scenario.scenario.entity.form;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.serializer.ToStringSerializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "拖动添加平台", description = "拖动添加平台")
public class PlatformAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;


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
    private String heading;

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

    /**
     * 高度参考
     */
    @ApiModelProperty(value = "高度参考", required = false)
    private String altitudeReference;

    /**
     * 脚本路径
     * */
    @ApiModelProperty(value = "脚本路径", required = false)
    private String sourcePath;
}
