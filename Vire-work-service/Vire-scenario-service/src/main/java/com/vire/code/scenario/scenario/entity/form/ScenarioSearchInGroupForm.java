package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.entity.form.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liaojc
 * @date 2024/8/29 17:40
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "想定列表查询信息")
public class ScenarioSearchInGroupForm extends BaseQueryForm {

    @ApiModelProperty(value = "项目库ID")
    private Long groupId;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "搜索, 根据场景名称或标签搜索")
    private String keyword;

    @ApiModelProperty(value = "标签搜索, 根据标签搜索")
    private String tag;

    @ApiModelProperty(value = "时间搜索")
    private String date;

    private String orderBy;

    private boolean asc;

    @ApiModelProperty(value = "是否为案例库")
    @JsonProperty(value = "isCase")
    private boolean isCase;
}
