package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定平台表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
@Data
@TableName("SXD_PLATFORM")
@ApiModel(value = "Platform", description = "想定平台表实体类")
public class Platform {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    @TableField("PLATFORM_NAME")
    private String platformName;

    /**
     * 平台类型
     */
    @ApiModelProperty("平台类型")
    @TableField("PLATFORM_TYPE")
    private String platformType;

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    @TableField("CAMP")
    private String camp;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    @TableField("LONGITUDE")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField("LATITUDE")
    private BigDecimal latitude;

    /**
     * 高度
     */
    @ApiModelProperty("高度")
    @TableField("ALTITUDE")
    private BigDecimal altitude;

    /**
     * 高度参考
     */
    @ApiModelProperty("高度参考")
    @TableField("ALTITUDE_REFERENCE")
    private String altitudeReference;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    @TableField("IS_DELETE")
    private String isDelete;

}
