package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 指挥链平台表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 16:04:49
 */
@Data
@TableName("SXD_CHAIN_COMMAND_PLATFORM")
@ApiModel(value = "ChainCommandPlatform", description = "指挥链平台表实体类")
public class ChainCommandPlatform {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 指挥链ID
     */
    @ApiModelProperty("指挥链ID")
    @TableField("CHAIN_ID")
    private Long chainId;

}
