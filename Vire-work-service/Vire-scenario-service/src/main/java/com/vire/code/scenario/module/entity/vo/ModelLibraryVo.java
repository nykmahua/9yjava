package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:20
 */
@ApiModel("模型库Vo")
@Data
public class ModelLibraryVo {

    private Long id;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    private String createdBy;

    private String updatedBy;

    @ApiModelProperty("模型库名称")
    private String name;

    @ApiModelProperty("文件id")
    private Long fileId;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("模型英文名")
    private String nameEn;

    @ApiModelProperty("是否公共模型库")
    private Integer isCommon;


    /**
     * 关联版本使用,不返回前端
     */
    @JsonIgnore
    @ApiModelProperty(hidden = true)
    private String uniqueId;

    @ApiModelProperty("模型库所有版本")
    private List<ModelLibraryVersionVo> versionList;

}
