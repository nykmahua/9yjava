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
@ApiModel("雷达目标特性RCS")
public class RadarForm {
	@ApiModelProperty(value = "随机ID")
	private String randomId;

	@ApiModelProperty(value = "模型库ID")
	@NotNull(message = "模型库ID不能为空")
	private Long libraryId;
	@ApiModelProperty(value = "组件sourceFile")
	@NotBlank(message = "组件相对路径不能为空")
	private String modulePath;
	@ApiModelProperty(value = "目标特性名")
	@NotBlank(message = "目标特性名不能为空")
	private String tgtSig;

	@ApiModelProperty(value = "目标的状态, default")
	private String aState;
	@ApiModelProperty(value = "目标的极化状态, \n" +
			"0	Default \n" +
			"1	Horizontal \n" +
			"2	Vertical \n" +
			"3	Slant 45 \n" +
			"4	Slant 135 \n" +
			"5	Left circular\n" +
			"6	Right circular\n" +
			"7	Number of polarizations")
	private int tgtPolarization;
	@ApiModelProperty(value = "目标的频率")
	private float freq;

}
