package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 10:53
 */
@ApiModel(value = "模型元数据实体")
@Data
public class ModelMetaInfoVo {

    /**
     * 模型名称
     */
    @ApiModelProperty(value = "模型名称")
    private String module;

    private String moduleCustomName;

    private String classification;

    private String modelClassification;

    private String modelTypeFir;

    private String modelTypeSec;

    /**
     * 军标
     */
    @ApiModelProperty(value = "军标")
    private String symbol;



    @ApiModelProperty(value = "缩放比例, 两位小数")
    private BigDecimal scale;

    @ApiModelProperty(value = "偏航角")
    private Integer azi;

    @ApiModelProperty(value = "俯仰角")
    private Integer pitch;

    @ApiModelProperty(value = "滚转角")
    private Integer roll;

    @ApiModelProperty(value = "X, 两位小数")
    private BigDecimal x;

    @ApiModelProperty(value = "Y, 两位小数")
    private BigDecimal y;

    @ApiModelProperty(value = "Z, 两位小数")
    private BigDecimal z;

    /**
     * MODEL_RESOURCE_LIBRARY表中的NAME
     */
    private String threeResource;
    private String imageResource;

    /**
     * 三维模型ID
     */
    @ApiModelProperty(value = "三维模型ID")
    private Long threeResourceId;

    private Long threeResourceFileId;

    private String threeResourceUrl;

    /**
     * 三维模型资源名称 MINIO_FILE_COMMON 表中的 ORIGINAL_NAME
     */
    private String threeResourceFileName;

    /**
     * 三维模型的缩略图ID
     */
    private String thumbnailFileId;

    /**
     * 偏转角度
     */
    @ApiModelProperty(value = "偏转角度")
    private Integer adjustAngle;

    /**
     * 图片资源
     */
    @ApiModelProperty(value = "图片资源ID")
    private Long imageResourceId;

    private Long imageResourceFileId;

    private String imageResourceUrl;

    /**
     * 图片名称 MINIO_FILE_COMMON 表中的 ORIGINAL_NAME
     */
    private String imageResourceFileName;


    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String described;

    @ApiModelProperty("国别")
    private String state;

    @ApiModelProperty("阵营")
    private String side;

    private String similarityTotal;

    private String similarityComp;

    private String similarityPerform;

    private String similarityProc;

    private String similarityWar;
}
