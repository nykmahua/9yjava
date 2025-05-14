package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.scenario.scenario.enums.experiment.FactorType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:09
 */
@Data
@ApiModel("实验方案批量添加因子")
public class AddAllExperimentFactorPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    /**
     * 方案ID
     */
    @NotNull(message = "方案ID不能为空")
    @ApiModelProperty(value = "方案ID", required = true)
    private Long designId;

    /**
     * 方案ID
     */
    @NotNull(message = "添加的所有因子不能为null")
    @ApiModelProperty(value = "添加的所有因子", required = true)
    @Valid
    private List<Item> factors;

    @Data
    @ApiModel("AddAllExperimentFactorPara-Item")
    public static class Item {

        /**
         * 因子名称
         */
        @NotBlank(message = "因子名称不能为空")
        @ApiModelProperty(value = "因子名称")
        private String name;

        /**
         * 因子路径名称
         */
        @NotBlank(message = "因子路径名称不能为空")
        @ApiModelProperty(value = "因子路径名称")
        private String pathName;

        /**
         * 因子中文名称
         */
        @ApiModelProperty(value = "因子中文名称")
        private String nameZh;

        /**
         * 因子类型
         */
        @NotNull(message = "因子类型不能为空")
        @ApiModelProperty("因子类型")
        private FactorType type;
    }

}
