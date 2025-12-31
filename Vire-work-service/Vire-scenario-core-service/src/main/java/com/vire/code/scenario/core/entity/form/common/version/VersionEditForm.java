package com.vire.code.scenario.core.entity.form.common.version;

import com.vire.code.scenario.core.aware.BusinessAware;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class VersionEditForm  implements BusinessAware {

    private Long id;

    /**
     * 版本号
     */
    @ApiModelProperty("版本号")
    private String versionNumber;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String description;

    /**
     * 业务ID
     */
    @ApiModelProperty("业务ID")
    private Long businessId;

    /**
     * 业务类型
     */
    @ApiModelProperty("业务类型")
    private String businessType;
}
