package com.vire.code.behavior.entity.vo.v2.behavior.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为库InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorLibraryInfoVO", description = "行为库InfoVO")
public class BehaviorLibraryInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 行为名称
     */
    @ApiModelProperty("行为名称")
    private String behaviorName;

    /**
     * 行为类型
     */
    @ApiModelProperty("行为类型")
    private String behaviorType;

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

    /**
     * 行为组ID
     */
    @ApiModelProperty("行为组ID")
    private Long groupId;

}
