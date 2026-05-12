package com.vire.code.behavior.entity.vo.v2.behavior.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-12 10:24:53
 */
@Data
@ApiModel(value = "BehaviorScriptFileInfoVO", description = "行为树脚本文件表(未被引用的脚本)InfoVO")
public class BehaviorScriptFileInfoVO {

    private Long id;

    /**
     * 文件名称
     */
    @ApiModelProperty("文件名称")
    private String name;

    /**
     * 是否目录(0:是;1:否)
     */
    @ApiModelProperty("是否目录(0:是;1:否)")
    private String direction;

    /**
     * 脚本
     */
    @ApiModelProperty("脚本")
    private String script;

    /**
     * 完整路径
     */
    @ApiModelProperty("完整路径")
    private String fullPath;

    /**
     * 行为ID
     */
    @ApiModelProperty("行为ID")
    private Long behaviorId;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;
}
