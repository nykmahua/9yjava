package com.vire.code.scenario.core.entity.model.version;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 版本表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:44:38
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SXD_VERSION")
@ApiModel(value = "Version", description = "版本表实体类")
public class Version extends BaseEntity {
    /**
     * 版本号
     */
    @ApiModelProperty("版本号")
    @TableField("VERSION_NUMBER")
    private String versionNumber;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    @TableField("DESCRIPTION")
    private String description;

    /**
     * 业务ID
     */
    @ApiModelProperty("业务ID")
    @TableField("BUSINESS_ID")
    private Long businessId;

    /**
     * 业务类型
     */
    @ApiModelProperty("业务类型")
    @TableField("BUSINESS_TYPE")
    private String businessType;
}
