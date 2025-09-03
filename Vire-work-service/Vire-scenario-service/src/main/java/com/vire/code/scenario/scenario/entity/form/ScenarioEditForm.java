package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 仿真想定表 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:00:56
 */
@ApiModel(value = "仿真想定表编辑表单对象", description = "仿真想定表编辑表单")
@Data
public class ScenarioEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空")
    @Min(value = 1, message = "非法主键!")
    @ApiModelProperty(value = "主键", required = true)
    private Long id;

    /**
     * 所属组ID
     */
    @ApiModelProperty(value = "所属组ID", required = false)
    private Long groupId;

    /**
     * 想定名称
     */
    @ApiModelProperty(value = "想定名称", required = false)
    private String scenarioName;

    /**
     * 描述信息
     */
    @ApiModelProperty(value = "描述信息", required = false)
    private String described;

    /**
     * 想定封面
     */
    @ApiModelProperty(value = "封面", required = false)
    private MultipartFile coverFile;

    /**
     * 作者
     */
    private String authorName;

    /**
     * 标签信息
     */
    @ApiModelProperty(value = "标签信息", notes = "标签信息，使用json字符串，例如：[\"tag1\",\"tag2\"]")
    private String tags;

    public void setTags(String tags) {
        if (StringUtils.isEmpty(tags)) {
            return;
        }
        this.tags = tags;
    }
}
