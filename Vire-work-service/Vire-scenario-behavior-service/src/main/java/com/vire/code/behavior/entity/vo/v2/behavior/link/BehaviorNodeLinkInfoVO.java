package com.vire.code.behavior.entity.vo.v2.behavior.link;

import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 行为与节点关联表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-16 16:30:30
 */
@Data
@ApiModel(value = "BehaviorNodeLinkInfoVO", description = "行为与节点关联表InfoVO")
public class BehaviorNodeLinkInfoVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("行为ID")
    private Long behaviorId;

    @ApiModelProperty("节点名称(脚本名)")
    private String nodeName;

    @ApiModelProperty("节点名称(中文)")
    private String nodeNameCn;

    @ApiModelProperty("节点类型")
    private String nodeType;

    @ApiModelProperty("父ID")
    private Long parentId;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("原始脚本")
    private String script;

    @ApiModelProperty(value = "额外脚本")
    private String extraScript;

    @ApiModelProperty(value = "变量")
    private List<BehaviorParamInfoVO> variables;

}
