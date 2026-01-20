package com.vire.code.instruction.entity.form.video;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class InstructionVideoEditForm {

    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty("使用说明模块ID")
    @NotNull(message = "使用说明模块ID不能为空")
    private Long instructionModuleId;

    @ApiModelProperty("视频标题")
    @NotBlank(message = "视频标题不能为空")
    private String title;

    @ApiModelProperty("视频地址")
    @NotBlank(message = "视频地址不能为空")
    private MultipartFile file;

    @ApiModelProperty("封面图")
    @NotBlank(message = "封面图不能为空")
    private MultipartFile coverFile;

    @ApiModelProperty("视频时长（秒）")
    @NotNull(message = "视频时长不能为空")
    private Integer duration;

    @ApiModelProperty("排序")
    @NotNull(message = "排序不能为空")
    private Integer sort;
}
