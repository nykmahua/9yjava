package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 *  VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@Data
@ApiModel(value = "Vo对象", description = "")
public class EvaluationDataInfoVo {

    private Integer id;

    /**
     * 数据集ID
     */
    @ApiModelProperty("数据集ID")
    private Integer dataSetId;

    /**
     * 平台/组件名称(外部数据为空)
     */
    @ApiModelProperty("平台/组件ID(外部数据为定值-1)")
    private String moduleName;

    /**
     * 0平台 1组件 2外部
     */
    @ApiModelProperty("数据源类型 0平台 1组件 2外部")
    private Integer sourceType;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 数据类型，double,int,string
     */
    @ApiModelProperty("数据类型，double,int,string")
    private Integer dataType;

}
