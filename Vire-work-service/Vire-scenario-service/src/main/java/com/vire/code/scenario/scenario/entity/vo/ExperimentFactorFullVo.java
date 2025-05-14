package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonRawValue;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 16:14
 */
@Data
@ApiModel("实验因子全量数据Vo")
public class ExperimentFactorFullVo {
    /**
     * 因子ID
     */
    @ApiModelProperty("因子ID")
    private Long id;
    /**
     * 方案id
     */
    @ApiModelProperty("方案id")
    private Long designId;
    /**
     * 因子排序
     */
    @ApiModelProperty("因子排序")
    private Integer orderNum;
    /**
     * 作用域
     */
    @ApiModelProperty("作用域")
    private String scope;
    /**
     * 因子名称
     */
    @ApiModelProperty("因子名称")
    private String name;

    /**
     * 因子中文名称
     */
    @ApiModelProperty("因子中文名称")
    private String nameZh;

    /**
     * 因子类型
     */
    @ApiModelProperty("因子类型")
    private String type;
    /**
     * 参数名称
     */
    @ApiModelProperty("参数名称")
    private String paramName;
    /**
     * 参数类型
     */
    @ApiModelProperty("参数类型")
    private String paramType;
    /**
     * 参数单位
     */
    @ApiModelProperty("参数单位")
    private String paramUnit;
    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    private String platformName;
    /**
     * 平台组件名称
     */
    @ApiModelProperty("平台组件名称")
    private String componentName;

    /**
     * 设计方法
     */
    @ApiModelProperty("设计方法")
    private String designMethod;
    /**
     * 设计方法参数
     */
    @ApiModelProperty("设计方法参数")
    @JsonRawValue
    private String methodParams;
    /**
     * 水平值
     */
    @ApiModelProperty("水平值")
    @JsonRawValue
    private String data;

}
