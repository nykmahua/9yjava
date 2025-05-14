package com.vire.code.behavior.entity.vo.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 原子行为表
 */
@ApiModel(value ="模型原子行为解析txtVO")
@Data
public class MAtomicActionParseVo implements Serializable {

    /**
     * 方案id
     */
    @ApiModelProperty(value = "方案id")
    private Long schemeId;

    /**
     * 关联id
     */
    @ApiModelProperty(value = "关联id")
    private Long relId;

    /**
     * 关联类型，模型类型/模型
     */
    @ApiModelProperty(value = "关联类型，模型类型/模型")
    private Integer relType;

    /**
     * 名称
     */
    @ApiModelProperty("方案名称")
    private String name;

    /**
     * 业务流程描述
     */
    @ApiModelProperty("业务流程描述")
    private String desc;

    /**
     * 方案json
     */
    @ApiModelProperty("方案回显json")
    private String schemeJson;

    /**
     * 传入c++的json
     */
    @ApiModelProperty("传入c++的json")
    private String actionJson;

    /**
     * 解析后的txt文件地址
     */
    @ApiModelProperty("解析后的txt文件地址")
    private String fileUrl;



    private static final long serialVersionUID = 1L;

}