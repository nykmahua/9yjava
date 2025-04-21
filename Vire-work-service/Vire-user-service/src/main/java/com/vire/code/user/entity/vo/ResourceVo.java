package com.vire.code.user.entity.vo;

import com.vire.code.base.entity.form.LicenseGenForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 用户可访问的资源信息
 *
 * @author luohuanran@vire.cn
 * @date 2024/12/10 17:06
 */
@Data
public class ResourceVo {

    private boolean admin;

    @ApiModelProperty(value = "LICENSE信息")
    private LicenseGenForm license;

    @ApiModelProperty(value = "拥有的权限集合")
    private List<String> resources;

}
