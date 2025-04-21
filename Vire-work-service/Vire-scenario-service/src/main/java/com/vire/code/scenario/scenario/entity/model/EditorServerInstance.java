package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 17:52
 */
@Data
@TableName("SXD_EDITOR_SERVER_INSTANCE")
public class EditorServerInstance {
    @TableId(value = "INSTANCE_ID",type = IdType.INPUT)
    private String instanceId;
    @TableField(value = "OWNER")
    private String owner;
    @TableField(value = "START_TIME")
    private LocalDateTime startTime;
    @TableField(value = "END_TIME")
    private String endTime;
    @TableField(value = "ALIVE")
    private Integer alive;
    @TableField(value = "LOADED_PLUGINS")
    private String loadedPlugins;
    @TableField(value = "SERVER_URL")
    private String serverUrl;
    @TableField(value = "USER_ID")
    private Long userId;
}
