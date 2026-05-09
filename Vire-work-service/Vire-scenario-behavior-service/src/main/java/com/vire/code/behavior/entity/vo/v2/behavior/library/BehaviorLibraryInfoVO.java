package com.vire.code.behavior.entity.vo.v2.behavior.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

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

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("行为名称")
    private String behaviorName;

    @ApiModelProperty("行为类型")
    private String behaviorType;

    @ApiModelProperty("标签")
    private List<String> tags;

    @ApiModelProperty(value = "行为库信息")
    private BehaviorLibraryInfoVO behaviorLibraryInfoVO;

}
