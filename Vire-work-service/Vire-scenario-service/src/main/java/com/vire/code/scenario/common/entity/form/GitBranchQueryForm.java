package com.vire.code.scenario.common.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/17 16:30
 */
@Data
public class GitBranchQueryForm {

    @ApiModelProperty(value = "远程GIT仓库Http地址")
    @NotBlank(message = "远程地址不能为空")
    private String remoteUri;

    @ApiModelProperty(value = "远程仓库访问令牌不能为空")
    @NotBlank(message = "远程仓库访问令牌不能为空")
    private String accessToken;
}
