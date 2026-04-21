package com.vire.code.scenario.scenario.entity.form;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 仿真想定表 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:00:56
 */
@Data
@ApiModel(value = "仿真想定表插入表单对象", description = "仿真想定表插入表单")
public class ScenarioAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 想定创建者
     */
    @ApiModelProperty(value = "想定创建者", required = false)
    @JsonIgnore
    private Long userId;

    /**
     * 所属组ID
     */
    @ApiModelProperty(value = "所属组ID", required = false)
    private Long groupId;

    /**
     * 想定名称
     */
    @ApiModelProperty(value = "想定名称")
    private String scenarioName;

    /**
     * 描述信息
     */
    @ApiModelProperty(value = "描述信息", required = false)
    private String described;

    @ApiModelProperty(value = "封面地址", required = false)
    private String coverUrl;

    @ApiModelProperty(value = "正在使用的想定文件", required = false)
    private Long fileId;

    /**
     * 启动文件列表
     */
    @ApiModelProperty(value = "启动文件列表")
    private String startUpTxt;

    /**
     * 正在使用的默认启动文件
     */
    @ApiModelProperty(value = "正在使用的默认启动文件")
    private String usedStartTxt;

    @ApiModelProperty(value = "是否为案例库", required = false)
    private Integer isCase;

    @ApiModelProperty(value = "标签信息")
    private String tags = "[]";

    @ApiModelProperty(value = "是否远程模型库")
    private Integer isRemote = 0;
    @ApiModelProperty(value = "远程模型库地址")
    private String remoteUri;
    @ApiModelProperty(value = "模型库的访问令牌")
    private String accessToken;
    @ApiModelProperty(value = "模型库的分支")
    private String branch;
    @ApiModelProperty(value = "模型库子目录，非必填")
    private String subDir;

    @ApiModelProperty(value = "是否附加初始化脚本")
    private Boolean withInitScripts = true;

    public void setTags(String tags) {
        if (StringUtils.isEmpty(tags) || !JSONUtil.isTypeJSON(tags)) {
            return;
        }
        this.tags = tags;
    }

    @ApiModelProperty(value = "模型库关联对象")
    @NotNull(message = "模型库关联对象不能为null")
    @Valid
    private List<LinkParam> libraryLink = new ArrayList<>();

    @Data
    @ApiModel("ScenarioAddForm-LinkParam")
    public static class LinkParam {
        @ApiModelProperty(value = "模型库id", required = true)
        @NotNull(message = "模型库id不能为空")
        private Long libraryId;
        @ApiModelProperty(value = "模型库版本id", notes = "为空时，表示追踪最新版")
        private Long versionId;
    }

    @ApiModelProperty(value = "想定文件格式")
    private String format;

    @JsonIgnore
    private String serialNumber;

    private String scenarioImage;

}
