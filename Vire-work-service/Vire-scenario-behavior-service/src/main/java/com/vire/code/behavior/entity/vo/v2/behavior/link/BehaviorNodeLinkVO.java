package com.vire.code.behavior.entity.vo.v2.behavior.link;

import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 行为与节点关联表VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-16 16:30:30
 */
@Data
@ApiModel(value = "BehaviorNodeLinkVO", description = "行为与节点关联表VO类")
public class BehaviorNodeLinkVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 行为ID
     */
    @ApiModelProperty("行为ID")
    private Long behaviorId;

    /**
     * 节点名称(脚本名)
     */
    @ApiModelProperty("节点名称(脚本名)")
    private String nodeName;

    /**
     * 节点名称(中文)
     */
    @ApiModelProperty("节点名称(中文)")
    private String nodeNameCn;

    /**
     * 节点类型
     */
    @ApiModelProperty("节点类型")
    private String nodeType;

    /**
     * 父ID
     */
    @ApiModelProperty("父ID")
    private Long parentId;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 变量
     */
    @ApiModelProperty("变量")
    private List<BehaviorParamVO> variables;

    /**
     * 原始脚本
     */
    @ApiModelProperty("原始脚本")
    private String script;

}
