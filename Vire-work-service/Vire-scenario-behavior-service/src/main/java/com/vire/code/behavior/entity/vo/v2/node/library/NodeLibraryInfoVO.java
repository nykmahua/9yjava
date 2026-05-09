package com.vire.code.behavior.entity.vo.v2.node.library;

import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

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

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("节点名称")
    private String nodeName;

    @ApiModelProperty("节点类型")
    private String nodeType;

    @ApiModelProperty("标签")
    private String tags;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "变量")
    private List<BehaviorParamInfoVO> variables;
}
