package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vire.code.scenario.module.entity.model.Resource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 模型与文献的映射
 *
 * @author luohuanran@vire.cn
 * @date 2024/12/6 9:09
 */
@Data
public class ModelLiteratureMapVo {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "模型ID")
    private Long modelId;

    @ApiModelProperty(value = "文献ID")
    private Long literatureId;

    @ApiModelProperty(value = "文献名称")
    private String literatureName;

    @ApiModelProperty(value = "上传时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date uploadTime;

    @ApiModelProperty(value = "分级")
    private Integer level;

    @ApiModelProperty(value = "分类")
    private Integer classify;

    public void read(Resource resource) {
        this.literatureName = resource.getName();
        this.uploadTime = resource.getCreatedTime();
        this.level = resource.getLevel();
        this.classify = resource.getClassify();
    }
}
