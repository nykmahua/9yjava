package com.vire.code.behavior.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/13 10:02
 */
@Data
public class BehaviorCategoryVo {

    @ApiModelProperty(value = "节点ID")
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty(value = "节点名称")
    private String name;

    @ApiModelProperty(value = "父节点ID")
    private Long parentId;

    @ApiModelProperty(value = "标签")
    private String label;

    /**
     * 树形节点分类
     */
    @ApiModelProperty(value = "节点的类型, CATEGORY: 分类, TARGET: 具体节点")
    private String nodeType;

    @ApiModelProperty(value = "行为类型, STATE/TREE")
    private String behaviorType;

    private List<BehaviorCategoryVo> children;

    @ApiModelProperty(value = "原子行为节点数据")
    private String json;

    @ApiModelProperty(value = "文件所在minio地址")
    private String minioPath;

    @ApiModelProperty(value = "描述")
    private String desc;

    @ApiModelProperty(value = "标签")
    private List<String> tags;

    @ApiModelProperty(value = "是否为推荐节点")
    private Boolean recommend;

    private String fileUrl;

    private String fileName;

    private String schemeJson;
    /**
     * 传入c++的json
     */
    private String actionJson;

    @ApiModelProperty(value = "方案类型(1.决策树 2.活动图 3.状态机 4.行为树)")
    private Integer schemeType;

    private String zipPath;

    @ApiModelProperty(value = "原子节点NODE类型")
    private Integer atomicActionNodeType;
}
