package com.vire.code.user.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author liaojc
 * @date 2024/8/26 18:08
 */
@ApiModel(value = "角色列表查询请求信息")
public class RoleListSearchReq {

    @ApiModelProperty(value = "关键字")
    private String keyword;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
