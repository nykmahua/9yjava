package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/20 10:36
 */
@Data
@ApiModel(value = "导出模型请求参数")
public class ExportModelReq {

    @NotNull(message = "模型库ID")
    private Long libraryId;

    //    @NotBlank(message = "导出名称不能为空")
    private String name;

    @NotEmpty(message = "请至少选择一个模型进行下载")
    private List<Long> modelIds;
}
