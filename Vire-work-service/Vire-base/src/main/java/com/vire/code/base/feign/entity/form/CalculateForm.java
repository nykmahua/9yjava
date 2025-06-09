package com.vire.code.base.feign.entity.form;

import com.google.gson.annotations.SerializedName;

/**
 * @author vire
 * @date 2022/7/5 11:55
 */
public class CalculateForm {

    /**
     * antennaParam
     */
    @SerializedName("Antenna_param")
    private Object antennaParam;

    public Object getAntennaParam() {
        return antennaParam;
    }

    public void setAntennaParam(Object antennaParam) {
        this.antennaParam = antennaParam;
    }
}
