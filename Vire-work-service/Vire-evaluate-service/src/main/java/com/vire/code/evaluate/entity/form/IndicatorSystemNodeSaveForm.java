package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 指标体系节点 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "指标体系节点保存表单对象", description = "指标体系节点插入表单")
public class IndicatorSystemNodeSaveForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "节点id", required = false)
    private Integer id;

    /**
     * 父节点ID，根节点可为空
     */
    @ApiModelProperty(value = "父节点ID", required = false)
    private Integer parentId;

    /**
     * 指标体系ID
     */
    @ApiModelProperty(value = "指标体系ID", required = true)
    @NotNull
    private Integer indicatorSystemId;

    /**
     * 指标ID
     */
    @ApiModelProperty(value = "指标ID", required = true)
    @NotNull
    private Integer indicatorId;


    public Integer getId() {
        return id;
    }

    public IndicatorSystemNodeSaveForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemNodeSaveForm setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public Integer getIndicatorSystemId() {
        return indicatorSystemId;
    }

    public IndicatorSystemNodeSaveForm setIndicatorSystemId(Integer indicatorSystemId) {
        this.indicatorSystemId = indicatorSystemId;
        return this;
    }

    public Integer getIndicatorId() {
        return indicatorId;
    }

    public IndicatorSystemNodeSaveForm setIndicatorId(Integer indicatorId) {
        this.indicatorId = indicatorId;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemNodeSaveForm{" +
                "id=" + id +
                ", parentId=" + parentId +
                ", indicatorSystemId=" + indicatorSystemId +
                ", indicatorId=" + indicatorId +
                '}';
    }
}
