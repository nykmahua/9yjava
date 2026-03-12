package com.vire.code.behavior.entity.form;

import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.enums.BehaviorCategoryNodeTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class BehaviorAtomicUpdateForm {

    @ApiModelProperty(value = "id", required = true)
    @NotNull(message = "id")
    private Long id;

    @ApiModelProperty(value = "节点名称", required = true)
    @Length(max = 100, message = "长度限制为100个字符")
    private String name;

    @ApiModelProperty(value = "父节点ID")
    private Long parentId = 0L;

    /**
     * 文本内容
     *
     * @see BehaviorCategoryDataTypeEnum
     */
    @ApiModelProperty(value = "文本内容")
    private String text;

    /**
     * 树形节点分类
     *
     * @see BehaviorCategoryNodeTypeEnum
     */
    @ApiModelProperty(value = "节点的类型, CATEGORY: 分类, DATA: 数据节点", required = true)
    @NotBlank(message = "节点的类型不能为空")
    private String nodeType;

    private List<String> tags;


}
