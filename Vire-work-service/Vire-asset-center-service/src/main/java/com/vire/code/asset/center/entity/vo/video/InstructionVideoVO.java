package com.vire.code.asset.center.entity.vo.video;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class InstructionVideoVO {

    @ApiModelProperty("视频标题")
    private String title;

    @ApiModelProperty("视频路径")
    private String videoFileName;

    @ApiModelProperty(value = "视频桶")
    private String videoBucket;

    @ApiModelProperty("封面路径")
    private String coverPath;

    @ApiModelProperty(value = "封面桶")
    private String coverBucket;

    @ApiModelProperty("视频时长（秒）")
    private Integer duration;
}
