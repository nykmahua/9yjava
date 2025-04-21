package com.vire.code.scenario.common.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:10
 */
@Data
@ApiModel(value = "回收站记录实体信息")
public class RecycleVo {

    @ApiModelProperty(value = "回收站记录ID")
    private Long id;

    private Long sourceId;

    @ApiModelProperty(value = "回收站记录来源名称")
    private String sourceName;

    /**
     * 操作记录进入回收站的用户ID
     */
    private Long userId;

    @ApiModelProperty(value = "删除记录的用户名称")
    private String userName;

    /**
     * 删除时间
     */
    @ApiModelProperty(value = "删除记录的时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deletedTime;

    /**
     * 0想定, 1模型, 2案例, 3回放记录, 4指标体系, 5三维模型, 6二维图片, 7任务
     */
    private Integer type;
}
