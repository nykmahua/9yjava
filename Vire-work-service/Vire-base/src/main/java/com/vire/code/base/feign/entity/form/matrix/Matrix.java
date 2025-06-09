package com.vire.code.base.feign.entity.form.matrix;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.base.feign.entity.form.frequency.children.DeviceInfo;
import com.vire.code.base.feign.entity.form.frequency.children.GeneticChromosome;
import com.vire.code.base.feign.entity.form.frequency.children.NetworkInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;


/**
 * 四级预测
 *
 * @author vire
 * @date 2022-09-01 10:11:29
 */
@ApiModel("四级预测")
public class Matrix implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 组网信息
     *
     * @author vire
     * @date 2022-09-01 10:11:29
     */
    @ApiModelProperty("组网信息")
    @JsonProperty("networks")
    private List<NetworkInfo> networks;

    /**
     * 所有设备信息
     *
     * @author vire
     * @date 2022-09-01 10:11:29
     */
    @ApiModelProperty("所有设备信息")
    @JsonProperty("devices")
    private List<DeviceInfo> devices;

    /**
     * 基因信息，该数据来源方案分析中输出数据【选择哪个方案输入哪个基因信息】
     *
     * @author vire
     * @date 2022-09-01 10:11:29
     */
    @ApiModelProperty("基因信息，该数据来源方案分析中输出数据【选择哪个方案输入哪个基因信息】")
    @JsonProperty("_individual")
    private GeneticChromosome individual;

    /**
     * 计算方式
     *
     * @author vire
     * @date 2022-09-01 10:11:29
     */
    @ApiModelProperty("计算方式")
    @JsonProperty("caltype")
    private Integer caltype;

    public List<NetworkInfo> getNetworks() {
        return networks;
    }

    public Matrix setNetworks(List<NetworkInfo> networks) {
        this.networks = networks;
        return this;
    }

    public List<DeviceInfo> getDevices() {
        return devices;
    }

    public Matrix setDevices(List<DeviceInfo> devices) {
        this.devices = devices;
        return this;
    }

    public GeneticChromosome getIndividual() {
        return individual;
    }

    public Matrix setIndividual(GeneticChromosome individual) {
        this.individual = individual;
        return this;
    }

    public Integer getCaltype() {
        return caltype;
    }

    public Matrix setCaltype(Integer caltype) {
        this.caltype = caltype;
        return this;
    }

}