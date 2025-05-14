package com.vire.code.behavior.entity.req;

import lombok.Data;

import java.util.List;

@Data
public class SxdScenarioPushXt {

    //上报数据类型（固定值：想定）
    private String type;

    //上报通道标识
    private String channelGuid;

    //上报人
    private String creator;

    //集合
    private List<SxdScenarioList> list;

}
