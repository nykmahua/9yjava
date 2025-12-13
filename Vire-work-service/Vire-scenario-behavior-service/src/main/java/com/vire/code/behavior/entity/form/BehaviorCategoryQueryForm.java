package com.vire.code.behavior.entity.form;

import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/13 10:40
 */
@Data
public class BehaviorCategoryQueryForm {

    @ApiModelProperty(value = "搜索")
    private String keyword;

    /**
     * 数据的分类, 行为/原子行为节点/逻辑节点
     *
     * @see BehaviorCategoryDataTypeEnum
     */
    @ApiModelProperty(hidden = true)
    private String type;

//    /**
//     * 数据的分类, 活动图
//     *
//     * @see BehaviorCategoryDataTypeEnum
//     */
//    @ApiModelProperty(hidden = true)
//    private String activityType;
//
//    /**
//     * 数据的分类, 状态机
//     *
//     * @see BehaviorCategoryDataTypeEnum
//     */
//    @ApiModelProperty(hidden = true)
//    private String stateType;
//
//    /**
//     * 数据的分类, 状态机
//     *
//     * @see BehaviorCategoryDataTypeEnum
//     */
//    @ApiModelProperty(hidden = true)
//    private String decisionType;

    @ApiModelProperty(value = "标签")
    private List<String> tags;

}
