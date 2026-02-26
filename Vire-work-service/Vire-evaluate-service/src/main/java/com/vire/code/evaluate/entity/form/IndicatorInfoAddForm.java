package com.vire.code.evaluate.entity.form;

import com.vire.code.evaluate.entity.model.IndicatorInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指标信息 插入表单对象
 * </p>
 */
@Data
@ApiModel(value = "指标信息插入表单对象", description = "指标信息插入表单")
public class IndicatorInfoAddForm {
    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = true)
    @NotBlank
    private String name;

    /**
     * 描述信息
     */
    @ApiModelProperty(value = "描述信息", required = false)
    private String description;

    /**
     * 指标等级：1、2、3级指标
     */
    @ApiModelProperty(value = "指标等级：1、2、3级指标", required = true)
    @Range(min = 1, max = 3)
    private Integer level;

    /**
     * 指标类型，静态指标0 动态指标1
     */
    @ApiModelProperty(value = "指标类型，静态指标0 动态指标1", required = true)
    private Integer indicatorType;

    /**
     * 数据类型type(double、boolean) {"type":"double"}
     */
    @ApiModelProperty(value = "数据类型type(double、boolean) {\"type\":\"double\"}", required = true)
    private String dataProperties;

    /**
     * 表达式
     */
    @ApiModelProperty(value = "表达式", required = true)
    private String formula;

    /**
     * 数据变量,[{"name":"A","dataItemId":1}]
     */
    @ApiModelProperty(value = "数据变量,[{\"name\":\"A\",\"dataItemId\":1}]", required = true)
    private List<Map<String, Object>> dataVariables;

    /**
     * 指标自定义算子ID
     */
    @ApiModelProperty("算子ID")
    private Integer indicatorOperatorId;

    /**
     * 数据绑定
     */
    @ApiModelProperty(value = "数据绑定")
    private IndicatorInfo.DataBinding dataBinding;

}
