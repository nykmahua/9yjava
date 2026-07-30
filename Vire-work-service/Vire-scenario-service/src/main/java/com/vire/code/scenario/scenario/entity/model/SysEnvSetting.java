package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 仿真想定表实体类
 * </p>
 *
 * @author vire
 * @date 2024-05-14 21:00:56
 */
@Data
@TableName("SYS_ENV_SETTING")
public class SysEnvSetting  {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     *
     */
    @TableField("SCENARIO_ID")
    private String scenarioId;

    /**
     *
     */
    @TableField("TEMPLATE")
    private String template;


}
