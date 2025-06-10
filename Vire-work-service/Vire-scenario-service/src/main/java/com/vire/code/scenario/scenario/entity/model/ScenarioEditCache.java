package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 想定打开的记录表，可以通过该表实现多个运行中的想定服务能互相知道彼此打开的想定
 * > 想定打开将增加一条记录，同一个想定多次打开只存在一条记录，该Record记录了想定实际被打开的服务器
 * > 同一个想定都会在同一个服务中被打开，不同用户打开的信息将会记录在服务的内存中，服务停止将会被清除
 *
 * > 想定服务重启将会主动清除该表中属于当前服务的记录（避免服务意外关闭未及时清除记录）
 * > 想定服务检查具体的想定是否处于打开记录时，应该先获取当前存活的想定服务，清除非存活的想定记录
 * > 想定服务运行过程中应主动定期检查过期的打开想定，若过期应及时清除表中的记录
 *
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

    /**
     * 想定服务的唯一标识符，用于区分 打开想定的想定服务，
     * 服务重启时也负责将未及时删除的打开记录清除，方便想定能再次打开
     */
    @TableField(value = "SERVER_UNIQUE")
    private String serverUnique;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    /**
     * 更新时间
     */
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;

}
