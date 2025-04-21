package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuql
 * @description:
 * @date 2024/5/8 14:35
 */
@Data
@ApiModel("雷达探测性能参数")
public class RadarSearchForm {
	@ApiModelProperty(value = "随机ID")
	private String randomId;

	@ApiModelProperty(value = "模型库ID")
	@NotNull(message = "模型库ID不能为空")
	private Long libraryId;

	@ApiModelProperty("雷达的类型名称")
	@NotBlank(message = "雷达类型名称不能为空")
	private String sensorTypeName;
	@ApiModelProperty(value = "组件sourceFile")
	@NotBlank(message = "组件文件相对路径不能为空")
	private String modulePath;

	@ApiModelProperty("目标特性值，单位m^2")
	private Integer rcs;
	@ApiModelProperty("方位的最大值")
	private Double aziMax;
	@ApiModelProperty("方位的最小值")
	private Double aziMin;
	@ApiModelProperty("方位的步进")
	private Double aziStep;
	@ApiModelProperty("目标高度")
	private Double atitude;
	@ApiModelProperty("俯仰的最大值")
	private Double eleMax;
	@ApiModelProperty("俯仰的最小值")
	private Double eleMin;
	@ApiModelProperty("俯仰的步进")
	private Double eleStep;

}
