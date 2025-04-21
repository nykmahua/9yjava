package com.vire.code.scenario.common.core.sync;

import lombok.Data;

/**
 * 同步远程仓库的信息
 * @author luohuanran@vire.cn
 * @date 2025/3/17 9:45
 */
@Data
public class SyncRemoteRepositoryTaskInfo {

    // 根据实际可选为 MODEL_LIBRARY / SCENARIO
    private String type;

    // 对应的模型ID 和 想定ID
    private Long sourceId;
}
