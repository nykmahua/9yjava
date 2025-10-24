package com.vire.code.scenario.module.entity.vo;

import com.vire.code.scenario.common.utils.TreeNode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PlatCategoryTreeVo implements TreeNode<Long, PlatCategoryTreeVo> {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty(value = "是否可见")
    private boolean visible;

    @ApiModelProperty(value = "父ID")
    private Long parentId;

    @ApiModelProperty(value = "子类型")
    private List<PlatCategoryTreeVo> children;

}
