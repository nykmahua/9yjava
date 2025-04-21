package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/9 13:39
 */
@ApiModel(value = "添加文献并关联至当前模型")
@Data
public class ModelLiteratureAddForm {

    @ApiModelProperty(value = "平台模型ID")
    @NotNull(message = "平台模型ID不能为空")
    private Long modelId;

    @ApiModelProperty(value = "文献列表")
    @NotEmpty(message = "文献列表不能为空")
    private List<MultipartFile> files;

    private Integer level = 1;
    private Integer classify = 1;

}
