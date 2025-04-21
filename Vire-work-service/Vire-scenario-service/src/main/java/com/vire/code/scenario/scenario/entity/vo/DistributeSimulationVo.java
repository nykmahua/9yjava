package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 分布式仿真配置表 VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-20 15:35:33
 */
@ApiModel(value = "分布式仿真配置表Vo对象", description = "分布式仿真配置表")
public class DistributeSimulationVo extends BaseQueryVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 广播
     */
    @ApiModelProperty("广播")
    private String broadcast;

    /**
     * 调试模式
     */
    @ApiModelProperty("调试模式")
    private Boolean debug;

    /**
     * 应用
     */
    @ApiModelProperty("应用")
    private String application;

    /**
     * 地址
     */
    @ApiModelProperty("地址")
    private String site;

    /**
     * 自动开始
     */
    @ApiModelProperty("自动开始")
    private Boolean autostart;


    /**
     * 接收端口
     */
    @ApiModelProperty("接收端口")
    private Integer receivePort;

    /**
     * 发送端口（可以和接收端口一样）
     */
    @ApiModelProperty("发送端口（可以和接收端口一样）")
    private Integer sendPort;

    /**
     * 组播（多播）
     */
    @ApiModelProperty("组播（多播）")
    private String multicast;

    /**
     * 单播
     */
    @ApiModelProperty("单播")
    private String unicast;

    /**
     * 各类连接，json
     */
    @ApiModelProperty("各类连接，json")
    private String connections;

    /**
     * 平台可用性，json
     */
    @ApiModelProperty("平台可用性，json")
    private String platformAvailability;

    /**
     *  广播类型,1单播，2组播，3广播
     */
    @ApiModelProperty("broadcast_type")
    private Integer broadcastType;

    /**
     *  子网掩码
     */
    @ApiModelProperty("subnet_mask")
    private String subnetMask;


    @Override
    public Long getId() {
        return id;
    }

    @Override
    public DistributeSimulationVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public DistributeSimulationVo setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public String getBroadcast() {
        return broadcast;
    }

    public DistributeSimulationVo setBroadcast(String broadcast) {
        this.broadcast = broadcast;
        return this;
    }

    public Boolean getDebug() {
        return debug;
    }

    public DistributeSimulationVo setDebug(Boolean debug) {
        this.debug = debug;
        return this;
    }

    public String getApplication() {
        return application;
    }

    public DistributeSimulationVo setApplication(String application) {
        this.application = application;
        return this;
    }

    public String getSite() {
        return site;
    }

    public DistributeSimulationVo setSite(String site) {
        this.site = site;
        return this;
    }

    public Boolean getAutostart() {
        return autostart;
    }

    public DistributeSimulationVo setAutostart(Boolean autostart) {
        this.autostart = autostart;
        return this;
    }

    public Integer getReceivePort() {
        return receivePort;
    }

    public DistributeSimulationVo setReceivePort(Integer receivePort) {
        this.receivePort = receivePort;
        return this;
    }

    public Integer getSendPort() {
        return sendPort;
    }

    public DistributeSimulationVo setSendPort(Integer sendPort) {
        this.sendPort = sendPort;
        return this;
    }

    public String getMulticast() {
        return multicast;
    }

    public DistributeSimulationVo setMulticast(String multicast) {
        this.multicast = multicast;
        return this;
    }

    public String getUnicast() {
        return unicast;
    }

    public DistributeSimulationVo setUnicast(String unicast) {
        this.unicast = unicast;
        return this;
    }

    public String getConnections() {
        return connections;
    }

    public DistributeSimulationVo setConnections(String connections) {
        this.connections = connections;
        return this;
    }

    public String getPlatformAvailability() {
        return platformAvailability;
    }

    public DistributeSimulationVo setPlatformAvailability(String platformAvailability) {
        this.platformAvailability = platformAvailability;
        return this;
    }

    public Integer getBroadcastType() {
        return broadcastType;
    }

    public DistributeSimulationVo setBroadcastType(Integer broadcastType) {
        this.broadcastType = broadcastType;
        return this;
    }

    public String getSubnetMask() {
        return subnetMask;
    }

    public DistributeSimulationVo setSubnetMask(String subnetMask) {
        this.subnetMask = subnetMask;
        return this;
    }

    @Override
    public String toString() {
        return "DistributeSimulationVo{" +
                "id=" + id +
                ", scenarioId=" + scenarioId +
                ", broadcast='" + broadcast + '\'' +
                ", debug=" + debug +
                ", application='" + application + '\'' +
                ", site='" + site + '\'' +
                ", autostart=" + autostart +
                ", receivePort=" + receivePort +
                ", sendPort=" + sendPort +
                ", multicast='" + multicast + '\'' +
                ", unicast='" + unicast + '\'' +
                ", connections='" + connections + '\'' +
                ", platformAvailability='" + platformAvailability + '\'' +
                ", broadcastType=" + broadcastType +
                ", subnetMask=" + subnetMask +
                '}';
    }
}
