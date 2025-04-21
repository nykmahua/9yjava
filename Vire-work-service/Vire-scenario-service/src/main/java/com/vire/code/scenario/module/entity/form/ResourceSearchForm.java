package com.vire.code.scenario.module.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 19:35
 */
@Data
public class ResourceSearchForm extends BaseQueryForm {

    @ApiModelProperty(value = "关键词, 名称搜索")
    private String keyword;

    @ApiModelProperty(value = "资源类型, 1三维模型, 2二维图片, 3文献")
    @NotNull(message = "资源类型不能为空")
    private Integer type;

    @ApiModelProperty(value = "分类, [平台模型.空中平台.攻击机]")
    private String category;

    @ApiModelProperty(value = "排序字段")
    private String orderBy;
    @ApiModelProperty(value = "排序规则")
    private boolean asc;

    private String randomId;
}
