package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 指标-评估数据关联 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@Data
@ApiModel(value = "指标-评估数据关联插入表单对象", description = "指标-评估数据关联插入表单")
public class IndicatorDataRelationAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 指标节点ID
     */
    @ApiModelProperty(value = "指标节点ID")
    @NotNull
    private Integer indicatorNodeId;

    /**
     * 模型路径
     */
    @ApiModelProperty(value = "模型路径")
    @NotNull
    private List<String> modulePaths;

    /**
     * 指标体系-数据集配置ID
     */
    @ApiModelProperty(value = "指标体系-数据集配置ID", required = false)
    @NotNull
    private Integer configId;
}
