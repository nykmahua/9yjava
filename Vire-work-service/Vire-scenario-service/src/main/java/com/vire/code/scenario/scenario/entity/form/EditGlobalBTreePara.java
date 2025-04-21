package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/24 15:21
 */
@Data
public class EditGlobalBTreePara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String platName;

    @ApiModelProperty("行为树名称")
    private String behaviorTreeName;

    private TreeNode behaviorTreeNode;

    @Data
    static public class TreeNode {
        @ApiModelProperty("节点名称")
        private String name;
        @ApiModelProperty("源文件")
        private String sourceFile;
        @ApiModelProperty("节点类型")
        private String type;
        @ApiModelProperty("子节点")
        private List<EditSinglePlatBehaviorTreePara.TreeNode> children = new ArrayList<>();
    }
}
