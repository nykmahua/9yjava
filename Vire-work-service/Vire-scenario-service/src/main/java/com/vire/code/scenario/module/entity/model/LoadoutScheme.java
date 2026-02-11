package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 挂载方案实体类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-12-10 14:18:37
 */
@Data
@TableName("EP_LOADOUT_SCHEME")
@ApiModel(value = "LoadoutScheme", description = "挂载方案实体类")
public class LoadoutScheme {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 方案名称
     */
    @ApiModelProperty("方案名称")
    @TableField("NAME")
    private String name;

    /**
     * 平台类型
     */
    @ApiModelProperty("平台类型ID")
    @TableField("PLATFORM_TYPE_ID")
    private Long platformTypeId;

    /**
     * 脚本
     */
    @ApiModelProperty("脚本压缩包ID")
    @TableField("SCRIPT_ARCHIVE_ID")
    private Long scriptArchiveId;

    /**
     * 模型初始脚本压缩包ID
     */
    @ApiModelProperty("模型初始脚本压缩包ID")
    @TableField("INITIAL_ARCHIVE_ID")
    private Long initialArchiveId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 模型库ID
     */
    @ApiModelProperty("模型库ID")
    @TableField("LIBRARY_ID")
    private Long libraryId;

}
