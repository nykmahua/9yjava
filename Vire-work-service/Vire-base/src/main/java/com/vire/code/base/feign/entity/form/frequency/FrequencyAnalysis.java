package com.vire.code.base.feign.entity.form.frequency;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.base.feign.entity.form.frequency.children.DeviceInfo;
import com.vire.code.base.feign.entity.form.frequency.children.GeneticParam;
import com.vire.code.base.feign.entity.form.frequency.children.capital.NetworkInfoCapital;

import java.io.Serializable;
import java.util.List;

/**
 * 用频方案分析
 *
 * @author tangfeihong
 * @date 2022/8/30 18:59
 */
public class FrequencyAnalysis implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 遗传信息参数
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_params")
    private GeneticParam param;

    /**
     * 场景组网参数
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("networks")
    private List<NetworkInfoCapital> networks;

    /**
     * 场景所有设备参数
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("devices")
    private List<DeviceInfo> devices;

    public GeneticParam getParam() {
        return param;
    }

    public void setParam(GeneticParam param) {
        this.param = param;
    }

    public List<NetworkInfoCapital> getNetworks() {
        return networks;
    }

    public void setNetworks(List<NetworkInfoCapital> networks) {
        this.networks = networks;
    }

    public List<DeviceInfo> getDevices() {
        return devices;
    }

    public void setDevices(List<DeviceInfo> devices) {
        this.devices = devices;
    }
}
