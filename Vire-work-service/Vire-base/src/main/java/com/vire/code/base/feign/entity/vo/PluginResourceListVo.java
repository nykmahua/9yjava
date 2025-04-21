package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PluginResourceListVo {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("上传用户id")
    private Long userId;

    @ApiModelProperty("文件id")
    private Long fileId;

    @ApiModelProperty("资源名称")
    private String resourceName;

    @ApiModelProperty("资源类型")
    private PluginResourceTypeEnum resourceType;

    @ApiModelProperty("是否自动加载插件")
    private Integer autoLoad;

    @ApiModelProperty("备注")
    private String mark;

    public enum PluginResourceTypeEnum {
        MODEL,//模型
        PLUGIN//插件
    }

}
