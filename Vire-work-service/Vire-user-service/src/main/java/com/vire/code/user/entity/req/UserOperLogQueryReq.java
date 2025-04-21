package com.vire.code.user.entity.req;

import com.vire.code.entity.form.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/8/27 17:49
 */
@ApiModel(value = "用户操作记录查询信息")
public class UserOperLogQueryReq extends BaseQueryForm {
    @ApiModelProperty(value = "用户ID")
    @NotNull(message = "用户ID不能为空")
    private Long userId;


    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
