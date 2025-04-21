package com.vire.code.task.entity.vo;

import com.vire.code.task.entity.model.TaskM;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/3 14:56
 */
@Data
public class TaskMVo extends TaskM {
    private String experimentName;
    private Integer count = 0;
}
