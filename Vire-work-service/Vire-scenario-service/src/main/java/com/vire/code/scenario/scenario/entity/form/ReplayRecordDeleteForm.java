package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 10:44
 */
@ApiModel(value = "删除回放文件请求信息")
@Data
public class ReplayRecordDeleteForm {

    @ApiModelProperty(value = "场景/案例ID")
    private Long sourceId;

    @ApiModelProperty(value = "回放文件分组ID")
    private Long groupId;

}
