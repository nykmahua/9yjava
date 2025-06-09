package com.vire.code.scenario.calculate.entity.form.track;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/** 轨迹点 Form
 * @author vire
 * @date 2022/7/16 10:18
 */
@ApiModel("轨迹点 Form")
public class LatLongHeightForm {

    /**
     * 经度
     */
    @ApiModelProperty(value = "经度"  )
    private Double longitude;
    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度"  )
    private Double latitude;
    /**
     * 高度
     */
    @ApiModelProperty(value = "高度"  )
    private Double height;

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

}
