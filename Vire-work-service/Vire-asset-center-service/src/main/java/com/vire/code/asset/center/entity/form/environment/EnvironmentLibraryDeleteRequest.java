package com.vire.code.asset.center.entity.form.environment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class EnvironmentLibraryDeleteRequest {

    @ApiModelProperty(value = "ID集合")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
