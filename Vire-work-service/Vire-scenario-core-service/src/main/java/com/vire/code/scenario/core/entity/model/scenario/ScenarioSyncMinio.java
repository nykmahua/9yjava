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
 * 想定同步minio表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-20 14:59:28
 */
@Data
@TableName("SXD_SCENARIO_SYNC_MINIO")
@ApiModel(value = "ScenarioSyncMinio", description = "想定同步minio表实体类")
public class ScenarioSyncMinio {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 是否同步minio；0：未同步；1：同步
     */
    @ApiModelProperty("是否同步minio；0：未同步；1：同步")
    @TableField("IS_SYNC")
    private Integer isSync;

}
