package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.scenario.scenario.enums.PluginResourceTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 17:34
 */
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

}
