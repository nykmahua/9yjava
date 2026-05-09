package com.vire.code.behavior.entity.vo.v2.behavior.group;

import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 行为组VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorGroupVO", description = "行为组VO类")
public class BehaviorGroupVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("行为组名称")
    private String name;

    @ApiModelProperty(value = "唯一ID")
    private String uniqueId;

    @ApiModelProperty(value = "行为库数据")
    private List<BehaviorLibraryVO> behaviorLibraryList;
}
