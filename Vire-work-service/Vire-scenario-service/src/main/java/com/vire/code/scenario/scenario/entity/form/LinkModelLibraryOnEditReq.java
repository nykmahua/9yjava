package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/20 13:52
 */
@Data
public class LinkModelLibraryOnEditReq {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "模型库关联对象", required = true)
    @NotNull(message = "模型库关联对象不能为null")
    @Valid
    private List<LinkParam> libraryLink;

    @Data
    @ApiModel("模型库关联对象")
    public static class LinkParam {
        @ApiModelProperty(value = "模型库id", required = true)
        @NotNull(message = "模型库id不能为空")
        private Long libraryId;
        @ApiModelProperty(value = "模型库版本id",notes = "为空时，表示追踪最新版")
        private Long versionId;
    }

}
