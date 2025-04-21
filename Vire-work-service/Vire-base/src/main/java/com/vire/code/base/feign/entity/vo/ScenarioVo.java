package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value = "想定Vo", description = "想定Vo")
@Data
public class ScenarioVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 想定创建者
     */
    @ApiModelProperty(value = "想定创建者")
    private Long userId;

    /**
     * 所属组ID
     */
    @ApiModelProperty("所属组ID")
    private Long groupId;

    /**
     * 想定名称
     */
    @ApiModelProperty("想定名称")
    private String scenarioName;

    /**
     * 描述信息
     */
    @ApiModelProperty("描述信息")
    private String described;

    /**
     * 想定完整JSON信息
     */
    @ApiModelProperty("想定完整JSON信息")
    private String scenarioJson;

    /**
     * 动静态(静态/0 动态/1)
     */
    @ApiModelProperty("动静态(静态/0 动态/1)")
    private Boolean dynamic;

    private String coverUrl;

    /**
     * 正在使用的想定文件id
     */

    private Long fileId;

    /**
     * 启动文件列表
     */
    @ApiModelProperty(value = "启动文件列表")
    private List<String> startUpTxt;

    @ApiModelProperty(value = "模型库ID")
    private Long libraryId;

}