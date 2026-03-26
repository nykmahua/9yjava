package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 18:48
 */
@Data
@TableName(value = "MODEL_RESOURCE_LIBRARY")
public class Resource {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "NAME")
    private String name;

    @TableField(value = "TYPE")
    private Integer type;

    @TableField(value = "CATEGORY")
    private String category;

    @TableField(value = "DESCRIBED")
    private String described;

    @TableField(value = "ADJUST_ANGLE")
    private Integer adjustAngle;

    @TableField(value = "SCALE")
    private BigDecimal scale;

    @TableField(value = "AZI")
    private Integer azi;

    @TableField(value = "PITCH")
    private Integer pitch;

    @TableField(value = "ROLL")
    private Integer roll;

    @TableField(value = "X")
    private String x;

    @TableField(value = "Y")
    private String y;

    @TableField(value = "Z")
    private String z;

    @TableField(value = "FILE_ID")
    private Long fileId;

    @TableField(value = "SUFFIX")
    private String suffix;

    @TableField(value = "CREATED_BY")
    private Long createdBy;

    @TableField(value = "UPDATED_BY")
    private Long updatedBy;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;

    /**
     * 缩略图ID，用于三维模型的缩略图展示
     */
    @TableField(value = "THUMBNAIL")
    private String thumbnailBase64;

    @TableField(value = "LINK_ADDRESS")
    private String linkAddress;

    @TableField(value = "IS_DELETE")
    private Integer isDelete;

    @TableField(value = "RANDOM_ID")
    private String randomId;

    @TableField(value = "EXPIRE_TIME")
    private Long expireTime;

    @TableField(value = "LEVEL")
    private Integer level;
    @TableField(value = "CLASSIFY")
    private Integer classify;

    @ApiModelProperty(value = "封面")
    @TableField("COVER_URL")
    private String coverUrl;

    @ApiModelProperty(value = "业务ID")
    @TableField("BUSINESS_ID")
    private Long businessId;
}
