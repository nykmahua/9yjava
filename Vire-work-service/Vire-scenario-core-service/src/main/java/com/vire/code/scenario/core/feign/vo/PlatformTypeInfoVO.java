package com.vire.code.scenario.core.feign.vo;

import com.vire.code.base.entity.vo.ParameterVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 平台类型详情
 */

@Data
public class PlatformTypeInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "高度")
    private BigDecimal altitude;

    @ApiModelProperty(value = "俯仰角")
    private BigDecimal heading;

    private String icon;

    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "经度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "平台类型名称")
    private String name;

    private String pitch;

    private String platType;

    private String roll;

    @ApiModelProperty(value = "阵营")
    private String side;

    private String speed;

    @ApiModelProperty(value = "国家")
    private String state;

    @ApiModelProperty(value = "3D模型")
    private Long model3d;

    @ApiModelProperty(value = "3D模型名称")
    private String model3dName;

    private List<ParameterVO> parameters;

    private List<ComponentInfo> components;


    @Data
    public static class ComponentInfo implements Serializable{

        private static final long serialVersionUID = 1L;

        private String name;

        private String customName;

        private String scriptVariables;

        private String type;

        private String modelTypeName;

        @ApiModelProperty(value = "脚本")
        private String template;

        private List<ParameterVO> parameters;

    }
}
