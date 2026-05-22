package com.vire.code.behavior.entity.vo.v2.node.library;

import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamJSONVO;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 节点库VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeLibraryVO", description = "节点库VO类")
public class NodeLibraryVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("节点名称")
    private String nodeName;

    @ApiModelProperty(value = "节点名称(中文)")
    private String nodeChineseName;

    @ApiModelProperty("节点类型")
    private String nodeType;

    @ApiModelProperty("标签")
    private List<String> tags;

    @ApiModelProperty(value = "组ID")
    private Long groupId;

    @ApiModelProperty(value = "参数")
    private List<BehaviorParamJSONVO> variables;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "唯一ID")
    private String uniqueId;

    @ApiModelProperty(value = "原始脚本")
    private String originalScript;

}
