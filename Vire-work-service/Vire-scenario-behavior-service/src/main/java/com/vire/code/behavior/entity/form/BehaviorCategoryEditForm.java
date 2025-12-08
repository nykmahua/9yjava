package com.vire.code.behavior.entity.form;

import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/13 9:47
 */
@Data
public class BehaviorCategoryEditForm {

    @ApiModelProperty(value = "节点ID", required = true)
    @NotNull(message = "节点ID不能为空")
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty(value = "节点名称", required = true)
    @NotBlank(message = "名称不能为空")
    private String name;

    @ApiModelProperty(value = "节点名称", required = true)
    private String desc;

    @ApiModelProperty(value = "标签", required = false)
    private List<String> tags;

    /**
     * 数据的分类, 行为/原子行为节点/逻辑节点
     *
     * @see BehaviorCategoryDataTypeEnum
     */
    @ApiModelProperty(hidden = true)
    private String type;

    @ApiModelProperty(value = "原子行为节点的文件", notes = "当添加原子行为节点时，改字段必须传值")
    private MultipartFile atomicBehaviorNodeFile;
}
