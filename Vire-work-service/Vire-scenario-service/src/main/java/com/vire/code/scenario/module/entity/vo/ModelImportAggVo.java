package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/22 10:37
 */
@Data
public class ModelImportAggVo {

    @ApiModelProperty(value = "从模型导入解析接口获取的randomId")
    @NotBlank(message = "randomId不能为空")
    private String randomId;

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库参数不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "导入的模型列表")
    @NotEmpty(message = "导入模型不能为空")
    private List<ModelImportInfoVo> importModels;

    @Data
    public static class ModelImportInfoVo {
        private String sourceFile;
        private String modelName;
        private Integer category;
    }

}
