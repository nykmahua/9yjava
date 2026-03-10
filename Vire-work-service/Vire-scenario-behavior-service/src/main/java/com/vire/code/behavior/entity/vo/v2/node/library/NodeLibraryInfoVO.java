package com.vire.code.behavior.entity.vo.v2.node.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 节点库InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeLibraryInfoVO", description = "节点库InfoVO")
public class NodeLibraryInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 节点名称
     */
    @ApiModelProperty("节点名称")
    private String nodeName;

    /**
     * 节点类型
     */
    @ApiModelProperty("节点类型")
    private String nodeType;

    /**
     * 标签
     */
    @ApiModelProperty("标签")
    private String tags;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String fileUrl;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    private String isDelete;

}
