package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 仿真想定表 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:00:56
 */
@ApiModel(value = "仿真想定表置顶表单", description = "仿真想定表置顶表单")
@Data
public class ScenarioTopForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空")
    @Min(value = 1, message = "非法主键!")
    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "置顶标记 1=置顶 0=取消置顶")
    private Integer isTop;
}
