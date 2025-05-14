package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

/**
 * 平台删除内部链接
 *
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:44
 */
@ApiModel(value = "平台编辑组件参数信息")
@Data
public class EditComponentReq {

    /**
     * 模型库名称
     */
    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "组件ID")
    @NotNull(message = "组件ID")
    private Long componentId;

    @ApiModelProperty(value = "组件名称")
    private String module;
    @ApiModelProperty("描述")
    private String described;

    @ApiModelProperty(value = "参数列表")
    @Valid
    private List<Param> params;

    @Data
    @ApiModel("平台编辑组件参数列表项")
    public static class Param {
        /**
         * 组件名
         */
        @ApiModelProperty(value = "目标组件参数名称")
        @NotBlank(message = "目标组件参数名称不能为空")
        private String tgtParamName;

        @ApiModelProperty(value = "目标组件参数值")
        @NotNull(message = "目标组件参数值不能为空")
        private String tgtParamVal;

        private String tgtParamLevel;

        private String tgtParamUnit;

        public String getTgtParamLevel() {
            return Objects.isNull(tgtParamLevel) ? "" : tgtParamLevel;
        }
    }


}
