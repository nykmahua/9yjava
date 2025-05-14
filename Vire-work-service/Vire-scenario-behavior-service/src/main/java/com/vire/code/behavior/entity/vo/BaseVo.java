package com.vire.code.behavior.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * VO 基类，提供公用字段显示
 *
 * @author liuxuan
 */
@ApiModel
@Data
public class BaseVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    private Date createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    private Date updatedTime;

    /**
     * 创建人员
     */
    @ApiModelProperty("创建人员")
    private String createdBy;

    /**
     * 更新人员
     */
    @ApiModelProperty("更新人员")
    private String updatedBy;
}
