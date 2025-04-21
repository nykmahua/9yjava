package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指标信息 编辑
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标信息编辑", description = "指标信息编辑")
public class IndicatorInfoEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ApiModelProperty(value = "id", required = true)
    @NotNull
    private Integer id;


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

    public IndicatorInfoEditForm() {
    }

    public Integer getId() {
        return id;
    }

    public IndicatorInfoEditForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getIndicatorType() {
        return indicatorType;
    }

    public void setIndicatorType(Integer indicatorType) {
        this.indicatorType = indicatorType;
    }

    public String getDataProperties() {
        return dataProperties;
    }

    public void setDataProperties(String dataProperties) {
        this.dataProperties = dataProperties;
    }

    public String getFormula() {
        return formula;
    }

    public void setFormula(String formula) {
        this.formula = formula;
    }

    public List<Map<String, Object>> getDataVariables() {
        return dataVariables;
    }

    public void setDataVariables(List<Map<String, Object>> dataVariables) {
        this.dataVariables = dataVariables;
    }

    @Override
    public String toString() {
        return "IndicatorInfoEditForm{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", level=" + level +
                ", indicatorType=" + indicatorType +
                ", dataProperties='" + dataProperties + '\'' +
                ", formula='" + formula + '\'' +
                ", dataVariables=" + dataVariables +
                '}';
    }
}
