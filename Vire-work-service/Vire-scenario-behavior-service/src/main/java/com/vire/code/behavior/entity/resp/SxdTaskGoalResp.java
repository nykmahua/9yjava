package com.vire.code.behavior.entity.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 任务目标表响应类
 * 
 * @author vire
 * @email vire
 * @date 2025-01-08 16:45:12
 */
@Data
@ApiModel(value ="任务目标表响应类")
public class SxdTaskGoalResp implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 目标id
	 */
	@ApiModelProperty("目标id")
	private Integer id;
	/**
	 * 想定id
	 */
	@ApiModelProperty("想定id")
	private String scenId;
	/**
	 * 属方id
	 */
	@ApiModelProperty("属方id")
	private String belongId;
	/**
	 * 目标名称
	 */
	@ApiModelProperty("目标名称")
	private String name;
	/**
	 * 目标类型
	 */
	@ApiModelProperty("目标类型")
	private String type;
	/**
	 * 描述
	 */
	@ApiModelProperty("描述")
	private String desc;
	/**
	 * 拓展字段
	 */
	@ApiModelProperty("拓展字段")
	private String extra;

}
