package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PlatAndTypeListVo {
    @ApiModelProperty(value = "实体")
    private List<Platform> platforms;

    @ApiModelProperty(value = "类型名称")
    private List<Platform> platformTypes;

    @Data
    public static class Platform {
        @ApiModelProperty(value = "名称")
        private String name;

        @ApiModelProperty(value = "阵营")
        private String side;
    }
}
