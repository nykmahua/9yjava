package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vire.code.scenario.reviewer.utils.csv.Column;
import lombok.Data;

@Data
public class NetworkTypology {
    @Column(value = "时间")
    @JsonIgnore
    private String time;
    @Column(value = "增加/删除")
    private String action;
    @Column(value = "发射平台")
    private String sourcePlatform;
    @Column(value = "发射通信设备")
    private String sourceDevice;
    @Column(value = "接收平台")
    private String targetPlatform;
    @Column(value = "接收通信设备")
    private String targetDevice;
    @Column(value = "网络名称")
    private String network;
}
