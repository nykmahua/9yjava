package com.vire.code.scenario.common.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.vire.code.scenario.common.utils.TreeNode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceLayerGroupVo implements TreeNode<Long, ResourceLayerGroupVo>, Comparable<ResourceLayerGroupVo> {

    @ApiModelProperty(name = "主键")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @JsonIgnore
    private Long parentId;

    @ApiModelProperty(value = "子分组")
    private List<ResourceLayerGroupVo> children;

    @ApiModelProperty(value = "图层")
    private List<ResourceLayerVo> layers;

    @Override
    public int compareTo(@NotNull ResourceLayerGroupVo o) {
        if (name == null) {
            return 1;
        }
        return name.compareTo(o.name);
    }

}
