package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 仿真想定表 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:00:56
 */
@ApiModel(value = "结束训练保存任务表单", description = "结束训练保存任务表单")
@Data
public class ScenarioTaskSaveForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "想定ID不能为空")
    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "另存标记 1=另存新任务 0=覆盖当前任务")
    private Integer isSaveNew;

    @ApiModelProperty(value = "另存为新任务的名称")
    private String newScenarioName;

    @ApiModelProperty(value = "本次注入的平台列表")
    private List<PlatformAddForm>  platformAddForms;

}
