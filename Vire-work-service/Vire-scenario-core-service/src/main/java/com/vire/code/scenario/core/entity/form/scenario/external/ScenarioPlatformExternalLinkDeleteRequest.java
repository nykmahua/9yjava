package com.vire.code.scenario.core.entity.form.scenario.external;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 想定平台外部链接删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 12:19:04
 */
@Data
@ApiModel(value = "ScenarioPlatformExternalLinkDeleteRequest", description = "想定平台外部链接删除请求")
public class ScenarioPlatformExternalLinkDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
