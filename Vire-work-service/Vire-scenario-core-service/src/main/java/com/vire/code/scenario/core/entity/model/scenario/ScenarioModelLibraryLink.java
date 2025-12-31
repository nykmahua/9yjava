package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 想定关联模型库表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 10:48:46
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_MODEL_LIBRARY_LINK")
@ApiModel(value = "ScenarioModelLibraryLink", description = "想定关联模型库表实体类")
public class ScenarioModelLibraryLink extends ScenarioBaseEntity {
    /**
     * 模型库ID
     */
    @ApiModelProperty("模型库ID")
    @TableField("MODEL_LIBRARY_ID")
    private Long modelLibraryId;

    /**
     * 模型库版本ID
     */
    @ApiModelProperty("模型库版本ID")
    @TableField("MODEL_LIBRARY_VERSION_ID")
    private Long modelLibraryVersionId;
}
