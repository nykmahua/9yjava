package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 组件类型列表Vo
 *
 * @author limeijin@vire.cn
 * @since 2024/10/22 14:04
 */
@Data
public class ComponentTreeListVo {
    @JsonProperty("传感器")
    private List<ComponentTreeVo> sensor = new ArrayList<>();
    @JsonProperty("推进器")
    private List<ComponentTreeVo> mover = new ArrayList<>();
    @JsonProperty("武器")
    private List<ComponentTreeVo> weapon = new ArrayList<>();
    @JsonProperty("通信")
    private List<ComponentTreeVo> comm = new ArrayList<>();
    @JsonProperty("处理器")
    private List<ComponentTreeVo> processor = new ArrayList<>();

    @Data
    @ApiModel("ComponentTreeListVo-ComponentTreeVo")
    public static class ComponentTreeVo {
        private String name;
        private List<ComponentTreeVo> children = new ArrayList<>();
    }

}

