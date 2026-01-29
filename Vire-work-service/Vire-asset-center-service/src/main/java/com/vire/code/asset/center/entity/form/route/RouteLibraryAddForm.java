package com.vire.code.asset.center.entity.form.route;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 路线表 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-11 09:52:09
 */
@Data
@ApiModel(value = "新增路径参数", description = "新增路径参数")
public class RouteLibraryAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 路线名称
     */
    @ApiModelProperty(value = "路线名称", required = true)
    @NotBlank(message = "路线名称不能为空！")
    private String routeName;

    /**
     * 轨迹点集合
     */
    @ApiModelProperty(value = "轨迹点集合", required = true)
    @NotNull(message = "路线名称不能为null")
    private List<TrackAddForm> trackList = new ArrayList<>();


    @ApiModelProperty(value = "起始点")
    private String startPoint;

    @ApiModelProperty(value = "终点")
    private String endPoint;

    @ApiModelProperty(value = "航程距离")
    private BigDecimal flightDistance;

}
