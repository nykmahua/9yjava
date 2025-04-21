package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 更新项目组成员
 *
 * @author luohuanran@vire.cn
 * @date 2025/2/26 16:00
 */
@ApiModel(value = "更新项目组成员", description = "更新项目组成员")
@Data
public class GroupUpdateMemberForm {

    @NotNull(message = "项目不能为空")
    @ApiModelProperty(value = "项目ID")
    private Long groupId;

    @ApiModelProperty(value = "项目成员id列表， 为空时表示移除所有成员")
    private List<Long> userIds;
}
