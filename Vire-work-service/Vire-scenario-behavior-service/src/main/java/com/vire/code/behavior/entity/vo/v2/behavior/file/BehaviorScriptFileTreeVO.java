package com.vire.code.behavior.entity.vo.v2.behavior.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BehaviorScriptFileTreeVO {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "父ID")
    private Long parentId;

    @ApiModelProperty(value = "文件名称")
    private String name;

    @ApiModelProperty(value = "是否目录")
    private String direction;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "业务ID")
    private Long businessId;

    @ApiModelProperty(value = "业务类型")
    private String businessType;

    @ApiModelProperty(value = "子节点")
    private List<BehaviorScriptFileTreeVO> children;
}
