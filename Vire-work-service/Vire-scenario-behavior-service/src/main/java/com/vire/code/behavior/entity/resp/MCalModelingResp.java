package com.vire.code.behavior.entity.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 模型计算建模表响应类
 * 
 * @author vire
 * @email vire
 * @date 2024-12-09 16:42:21
 */
@Data
@ApiModel(value ="模型计算建模表响应类")
public class MCalModelingResp implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty("主键")
	private String id;
	/**
	 * 名称
	 */
	@ApiModelProperty("名称")
	private String name;
	/**
	 * 类型
	 */
	@ApiModelProperty("类型")
	private String type;
	/**
	 * 描述
	 */
	@ApiModelProperty("描述")
	private String desc;
	/**
	 * 文件地址
	 */
	@ApiModelProperty("文件地址")
	private String fileUrl;
	/**
	 * 创建时间
	 */
	@ApiModelProperty("创建时间")
	private Date createdTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty("更新时间")
	private Date updatedTime;
	/**
	 * 创建人
	 */
	@ApiModelProperty("创建人")
	private String createdBy;
	/**
	 * 更新人
	 */
	@ApiModelProperty("更新人")
	private String updatedBy;

}
