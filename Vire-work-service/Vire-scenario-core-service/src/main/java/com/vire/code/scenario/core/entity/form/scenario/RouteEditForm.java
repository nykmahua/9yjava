package com.vire.code.scenario.core.entity.form.scenario;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author vire
 * @since 2024-05-11 09:52:09
 */
@Data
@ApiModel(value = "编辑路径参数", description = "编辑路径参数")
public class RouteEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;
    /**
     * 平台ID
     */
    @ApiModelProperty(value = "平台名称")
    @JsonProperty("platform")
    @JsonAlias("platformName")
    private String platformName = "";

    /**
     * 路线名称
     */
    @ApiModelProperty(value = "路线名称",required = true)
    @NotEmpty(message = "路线名称不能为空！")
    private String routeName;

    /**
     * 轨迹点集合
     */
    @ApiModelProperty(value = "轨迹点集合", required = true)
    @NotNull(message = "路线名称不能为null")
    private List<TrackAddForm> trackList = new ArrayList<>();

}
