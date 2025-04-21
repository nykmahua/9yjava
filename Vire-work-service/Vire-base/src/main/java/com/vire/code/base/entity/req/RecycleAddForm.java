package com.vire.code.base.entity.req;

import com.vire.code.base.constants.RecycleEnum;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 14:06
 */
@ApiModel(value = "回收站添加")
@Data
public class RecycleAddForm {

    @NotNull(message = "记录不能为空")
    private Long sourceId;

    /**
     * 0想定, 1模型, 2案例, 3回放记录, 4指标体系, 5三维模型, 6二维图片, 7任务
     * @see RecycleEnum
     */
    @NotNull(message = "类型不能为空")
    private Integer type;
}
