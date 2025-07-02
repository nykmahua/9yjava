package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author liaojc
 * @date 2024/3/22 9:53
 */
@ApiModel("模型树查询")
@Data
public class ModelTreeForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("模糊查询")
    private String platformSelect;

    @ApiModelProperty("阵营查询")
    private String sideSelect;
    @ApiModelProperty("过滤查询,传为空数组时则不过滤,传空对象时设置默认过滤值,传其他数组则过滤数组")

    private List<String> filterList;

    @ApiModelProperty("顶级节点id:9=平台模型,12平台组件模型,10=实体模型")
    @NotNull(message = "不能为空")
    private Long topId;

    @ApiModelProperty("模型库id")
    @NotNull(message = "模型库id不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "是否需要筛选可见性, true只返回可见的, false全部返回")
    private boolean filterVisible = true;

    @ApiModelProperty("国别查询")
    private String countrySelect;
}
