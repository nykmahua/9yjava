package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 内外部链接更新对象
 * </p>
 *
 * @author vire
 * @since 2024-05-11 09:52:09
 */
@ApiModel(value = "内外部链接更新对象", description = "内外部链接更新对象")
public class LinkForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 想定模型ID
     */
    @ApiModelProperty(value = "想定模型ID", required = true)
    @NotNull(message = "想定模型ID不能为空！")
    private Long scenarioModuleId;

    /**
     * 内部数据json
     */
    @ApiModelProperty(value = "内部数据json", required = false)
    private String modelInternalLinkBlob;

    /**
     * 外部数据json
     */
    @ApiModelProperty(value = "外部数据json", required = false)
    private String modelExternalLink;

    public Long getScenarioModuleId() {
        return scenarioModuleId;
    }

    public void setScenarioModuleId(Long scenarioModuleId) {
        this.scenarioModuleId = scenarioModuleId;
    }

    public String getModelInternalLinkBlob() {
        return modelInternalLinkBlob;
    }

    public void setModelInternalLinkBlob(String modelInternalLinkBlob) {
        this.modelInternalLinkBlob = modelInternalLinkBlob;
    }

    public String getModelExternalLink() {
        return modelExternalLink;
    }

    public void setModelExternalLink(String modelExternalLink) {
        this.modelExternalLink = modelExternalLink;
    }
}
