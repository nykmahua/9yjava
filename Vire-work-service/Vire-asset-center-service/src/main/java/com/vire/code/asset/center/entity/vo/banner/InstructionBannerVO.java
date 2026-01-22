package com.vire.code.asset.center.entity.vo.banner;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class InstructionBannerVO {

    @ApiModelProperty("一级标题")
    private String title;

    @ApiModelProperty("二级标题")
    private String subtitle;

    @ApiModelProperty("图片名称")
    private String fileName;

    @ApiModelProperty(value = "桶")
    private String bucket;
}
