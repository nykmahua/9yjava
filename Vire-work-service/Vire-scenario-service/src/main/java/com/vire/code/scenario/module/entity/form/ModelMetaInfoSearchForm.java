package com.vire.code.scenario.module.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 11:00
 */
@Data
@ApiModel(value = "模型元数据搜索")
public class ModelMetaInfoSearchForm extends BaseQueryForm {
    /**
     * 模型名称
     */
    @ApiModelProperty(value = "模型名称")
    @NotBlank(message = "模型名称不能为空")
    private String keyword;
}
