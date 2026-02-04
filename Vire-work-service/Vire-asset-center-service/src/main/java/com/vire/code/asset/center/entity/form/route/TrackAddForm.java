package com.vire.code.asset.center.entity.form.route;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 航迹表 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-11 09:52:09
 */
@Data
@ApiModel(value = "轨迹信息")
public class TrackAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String wayPointName;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    /**
     * 高度
     */
    @ApiModelProperty("高度")
    private String height;

    /**
     * 高度参考
     */
    @ApiModelProperty(value = "高度参考")
    private String altitudeReference;
}
