package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ReplayConfig {

    @ApiModelProperty(value = "书签")
    private List<Bookmark> bookmarks;

    @Data
    public static class Bookmark {

        @ApiModelProperty(value = "时间戳")
        private int timestamp;

        @ApiModelProperty(value = "颜色")
        private String color;

        @ApiModelProperty(value = "备注")
        private String remark;

    }

}