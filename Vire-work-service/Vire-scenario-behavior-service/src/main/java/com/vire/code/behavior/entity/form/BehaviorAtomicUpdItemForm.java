package com.vire.code.behavior.entity.form;

import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.enums.BehaviorCategoryNodeTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class BehaviorAtomicUpdItemForm {

    @ApiModelProperty(value = "id", required = true)
    private Long id;

    @ApiModelProperty(value = "原子行为名称", required = true)
    private String name;

    @ApiModelProperty(value = "原子行为描述")
    private String desc;

    /**
     * 数据的分类, 行为/原子行为节点/逻辑节点
     *
     * @see BehaviorCategoryDataTypeEnum
     */
    @ApiModelProperty(value = "数据的分类, 行为/原子行为节点/逻辑节点")
    private String type;
    /**
     * 树形节点分类
     *
     * @see BehaviorCategoryNodeTypeEnum
     */
    @ApiModelProperty(value = "节点的类型, CATEGORY: 分类, DATA: 数据节点", required = true)
    @NotBlank(message = "节点的类型不能为空")
    private String nodeType;


}
