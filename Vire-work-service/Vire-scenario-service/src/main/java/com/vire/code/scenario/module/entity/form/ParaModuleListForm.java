package com.vire.code.scenario.module.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liaojc
 * @date 2024/4/11 15:54
 */
@ApiModel("模型查询模型")
@Data
public class ParaModuleListForm extends BaseQueryForm {

    /**
     * 模型类型[实体模型下](平台模型、平台组件模型)
     */
    @ApiModelProperty(value = "类别, (平台模型、平台组件模型、行为模型)")
    private String category;

    /**
     *
     */
    @ApiModelProperty(value = "类型")
    private String type;


    @ApiModelProperty(value = "国别")
    private String state;

    /**
     * 模型名称搜索
     */
    @ApiModelProperty(value = "搜索")
    private String select;

    @ApiModelProperty(value = "模型库ID")
    private Long libraryId;

    @ApiModelProperty(value = "是否带详情")
    private boolean withDetail;

    @ApiModelProperty(value = "字段排序")
    private String orderBy;
    @ApiModelProperty(value = "正序/倒序")
    private boolean isAsc;

}
