package com.vire.code.behavior.entity.vo;

import com.vire.code.behavior.entity.model.model.MAtomicActionSchemeDo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author vire
 * @email vire
 * @date 2024-12-05 16:43:42
 */
@Data
public class MAtomicActionSchemeVo extends MAtomicActionSchemeDo {

	@ApiModelProperty(value = "标签")
	private String label;

	@ApiModelProperty(value = "副本内容")
	private String bakContent;
}
