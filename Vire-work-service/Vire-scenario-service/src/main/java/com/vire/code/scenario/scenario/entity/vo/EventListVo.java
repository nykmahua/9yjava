package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/9 14:41
 */
@Data
public class EventListVo {
    @ApiModelProperty("事件名称")
    private String name;
    @ApiModelProperty("当前值")
    private String state;
    @ApiModelProperty("事件列表")
    private List<Item> items = new ArrayList<>();
    @ApiModelProperty("子事件列表")
    private List<EventListVo> children = new ArrayList<>();

    @Data
    static public class Item {
        @ApiModelProperty("事件名称")
        private String name;
        @ApiModelProperty("当前值")
        private String state;
    }
}
