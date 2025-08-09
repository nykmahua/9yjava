package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LcForceExpandListVo {

    /**
     * 扩展字段ID
     */
    @ApiModelProperty("所属业务")
    private Long expandId;

    /**
     * 所属业务ID
     */
    @ApiModelProperty("所属业务ID")
    private Long operationId;

    /**
     * 所属业务
     */
    @ApiModelProperty("所属业务")
    private String operationName;

    /**
     * 扩展字段
     */
    @ApiModelProperty("扩展字段")
    private String key;

    /**
     * 扩展值
     */
    @ApiModelProperty("扩展值")
    private String value;


}
