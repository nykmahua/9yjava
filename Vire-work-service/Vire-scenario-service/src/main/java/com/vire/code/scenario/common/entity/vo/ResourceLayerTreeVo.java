package com.vire.code.scenario.common.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.vire.code.scenario.common.utils.TreeNode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceLayerTreeVo implements TreeNode<Long, ResourceLayerTreeVo>, Comparable<ResourceLayerTreeVo> {

    @ApiModelProperty(name = "主键")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "geojson")
    private String geojson;

    @ApiModelProperty(value = "节点类型")
    private NodeType nodeType;

    @ApiModelProperty(value = "是否可见")
    private boolean visible;

    @ApiModelProperty(value = "uuid")
    private String uuid;

    @JsonIgnore
    private Long parentId;

    @ApiModelProperty(value = "子数据")
    private List<ResourceLayerTreeVo> children;

    public enum NodeType {
        GROUP,
        LAYER
    }

}
