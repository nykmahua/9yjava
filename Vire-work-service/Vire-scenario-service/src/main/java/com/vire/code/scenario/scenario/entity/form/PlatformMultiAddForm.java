package com.vire.code.scenario.scenario.entity.form;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.serializer.ToStringSerializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel(value = "批量添加平台", description = "批量添加平台")
public class PlatformMultiAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "平台列表", required = true)
    @NotNull(message = "平台列表不能为空")
    @Valid
    List<PlatformInfo> platformList = new ArrayList<>();

    @Data
    @ApiModel("PlatformMultiAddForm-PlatformInfo")
    public static class PlatformInfo {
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
        @ApiModelProperty(value = "类型", required = true)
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
        @ApiModelProperty(value = "经度", required = true)
        @JSONField(serializeUsing = ToStringSerializer.class)
        private BigDecimal longitude;

        /**
         * 纬度
         */
        @ApiModelProperty(value = "纬度", required = true)
        @JSONField(serializeUsing = ToStringSerializer.class)
        private BigDecimal latitude;

        /**
         * 海拔
         */
        @ApiModelProperty(value = "海拔", required = true)
        @JSONField(serializeUsing = ToStringSerializer.class)
        private BigDecimal altitude;

        /**
         * 高度参考
         */
        @ApiModelProperty(value = "高度参考", required = true)
        private String altitudeReference;
    }

}
