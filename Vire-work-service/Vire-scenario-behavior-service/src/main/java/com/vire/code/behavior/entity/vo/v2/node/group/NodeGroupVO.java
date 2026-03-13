package com.vire.code.behavior.entity.vo.v2.node.group;

import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 节点分组表VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeGroupVO", description = "节点分组表VO类")
public class NodeGroupVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("节点分组名称")
    private String name;

    @ApiModelProperty("节点分组类型")
    private String nodeGroupType;

    @ApiModelProperty(value = "节点库数据")
    private List<NodeLibraryVO> nodeLibraryVOList;

}
