package com.vire.code.behavior.entity.resp;

import lombok.Data;

@Data
public class TrainTimeResp {

    private String id;
    /**
     * 作战时间t
     */
    private String startTime;
    /**
     * 倍速
     */
    private Double doubleSpeed;
    /**
     * 活动id
     */
    private String demotrainTrainId;
    /**
     * 天文时间t
     */
    private String astronomicalTime;


}
