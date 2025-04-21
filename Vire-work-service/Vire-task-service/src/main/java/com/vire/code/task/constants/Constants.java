package com.vire.code.task.constants;

import cn.hutool.core.io.FileUtil;

import java.nio.file.Paths;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 15:18
 */
public interface Constants {

    String TASK_HEARTBEAT_TIMEOUT_MESSAGE = "任务超时";

    String TASK_PROCESS_TIMEOUT_MESSAGE = "任务超时";

    String TASK_CACHE_TMP_PATH = Paths.get(FileUtil.getTmpDirPath(), "TaskCache").toAbsolutePath().toString();

    String TASK_BUCKET = "task";

}
