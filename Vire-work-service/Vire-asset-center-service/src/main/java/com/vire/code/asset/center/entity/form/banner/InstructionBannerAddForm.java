package com.vire.code.asset.center.entity.form.banner;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class InstructionBannerAddForm {

    @ApiModelProperty("一级标题")
    @NotBlank(message = "一级标题不能为空")
    private String title;

    @ApiModelProperty("二级标题")
    private String subtitle;

    @ApiModelProperty("图片URL")
    @NotNull(message = "图片不能为空")
    private MultipartFile file;

    @ApiModelProperty("使用说明模块ID")
    @NotNull(message = "使用说明模块ID不能为空")
    private Long instructionModuleId;

    @ApiModelProperty("排序")
    @NotNull(message = "排序不能为空")
    private Integer sort;
}
