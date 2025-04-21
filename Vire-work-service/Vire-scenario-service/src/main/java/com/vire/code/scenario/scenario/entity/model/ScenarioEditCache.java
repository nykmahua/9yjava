package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/11 16:54
 */
@Data
@TableName(value = "SXD_SCENARIO_EDIT_CACHE")
public class ScenarioEditCache {

    /**
     * 想定ID
     */
    @TableId(value = "SCENARIO_ID", type = IdType.NONE)
    private Long scenarioId;

    /**
     * 想定缓存ID
     */
    @TableField(value = "SCENARIO_EDIT_ID")
    private String scenarioEditId;

    /**
     * 启动文件的名称
     */
    @TableField(value = "START_FILE_NAME")
    private String startFileName;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    /**
     * 更新时间
     */
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;

}
