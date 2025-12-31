package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.BaseEntity;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 生成业务名称记录表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 17:07:39
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("GENERAL_BUSINESS_NAME_RECORD")
@ApiModel(value = "GeneralBusinessNameRecord", description = "生成业务名称记录表实体类")
public class GeneralBusinessNameRecord extends BaseEntity {
    /**
     * 业务ID
     */
    @ApiModelProperty("业务ID")
    @TableField("BUSINESS_ID")
    private Long businessId;

    /**
     * 版本ID
     */
    @ApiModelProperty("版本ID")
    @TableField("VERSION_ID")
    private Long versionId;

    /**
     * 业务名称
     */
    @ApiModelProperty("业务名称")
    @TableField("BUSINESS_NAME")
    private String businessName;

    /**
     * 生成次数
     */
    @ApiModelProperty("生成次数")
    @TableField("SERIAL_NUMBER")
    private Integer serialNumber;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    @TableField("BUSINESS_TYPE")
    private String businessType;
}
