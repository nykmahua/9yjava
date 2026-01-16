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

        @ApiModelProperty(value = "相机参数")
        private Camera camera;

        @ApiModelProperty(value = "备注")
        private String remark;

        @ApiModelProperty(value = "字幕")
        private String subtitle;

    }

    @Data
    public static class Camera {

        @ApiModelProperty(value = "目标点")
        private Destination destination;

        @ApiModelProperty(value = "姿态")
        private Orientation orientation;

    }

    @Data
    public static class Destination {

        @ApiModelProperty(value = "x")
        private double x;

        @ApiModelProperty(value = "y")
        private double y;

        @ApiModelProperty(value = "z")
        private double z;

    }

    @Data
    public static class Orientation {

        @ApiModelProperty(value = "方位角")
        private double heading;

        @ApiModelProperty(value = "俯仰角")
        private double pitch;

        @ApiModelProperty(value = "翻滚角")
        private double roll;

    }

}