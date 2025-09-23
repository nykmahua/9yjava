package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.entity.form.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/8/29 17:40
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "想定列表查询信息")
public class ScenarioSearchInGroupForm extends BaseQueryForm {

    @NotNull(message = "项目库ID不能为空")
    @ApiModelProperty(value = "项目库ID", required = true)
    private Long groupId;

    @ApiModelProperty(value = "搜索, 根据场景名称或标签搜索")
    private String keyword;

    @ApiModelProperty(value = "标签搜索, 根据标签搜索")
    private String tag;

    @ApiModelProperty(value = "时间搜索")
    private String date;

    private String orderBy;
    private boolean asc;
}
