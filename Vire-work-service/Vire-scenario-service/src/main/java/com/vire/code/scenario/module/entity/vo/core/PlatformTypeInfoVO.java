package com.vire.code.scenario.module.entity.vo.core;

import com.baomidou.mybatisplus.annotation.TableField;
import com.vire.code.base.entity.vo.ParameterVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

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

    private BigDecimal latitude;

    private BigDecimal longitude;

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

    @ApiModelProperty(value = "平台参数列表")
    private List<ParameterVO> parameters;

    @ApiModelProperty(value = "平台类型组件")
    private List<PlatformTypeInfoVO.ComponentInfo> components;


    @Data
    public static class ComponentInfo implements Serializable{

        private static final long serialVersionUID = 1L;

        private Long id;

        @ApiModelProperty(value = "组件原名称")
        private String name;

        @ApiModelProperty(value = "自定义组件名称")
        private String customName;

        private String scriptVariables;

        @ApiModelProperty(value = "组件类型；如：WSF_AIR_MOVER")
        private String type;

        @ApiModelProperty(value = "类型名称；如：传感器")
        private String modelTypeName;

        @ApiModelProperty(value = "脚本")
        private String template;

        @ApiModelProperty(value = "组件参数")
        private List<ParameterVO> parameters;

    }
}
