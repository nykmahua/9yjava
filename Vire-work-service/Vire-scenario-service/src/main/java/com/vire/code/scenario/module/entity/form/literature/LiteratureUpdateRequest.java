package com.vire.code.scenario.module.entity.form.literature;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "文件修改数据")
public class LiteratureUpdateRequest {

    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID")
    private Long id;

    @ApiModelProperty(value = "文献名称")
    @NotBlank(message = "文献名称不能为空")
    private String name;

    @ApiModelProperty(value = "情报等级")
    private Integer level;

    @ApiModelProperty(value = "情报类型")
    private Integer classify;

    @ApiModelProperty(value = "描述")
    private String described;

    @ApiModelProperty(value = "封面")
    private MultipartFile coverFile;
}
