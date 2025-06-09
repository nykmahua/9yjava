package com.vire.code.scenario.calculate.entity;

/**
 * 健康状态
 *
 * @author tangfeihong
 * @description:
 * @date 2022/7/26 8:59
 */
public class HealthStatus {

    /**
     * 状态,UP,DOWN,STARTING...
     *
     * @author tangfeihong
     * @description:
     * @date 2022/7/25 18:20
     */
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
