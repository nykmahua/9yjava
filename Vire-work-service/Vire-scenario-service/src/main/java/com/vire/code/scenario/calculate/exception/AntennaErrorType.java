package com.vire.code.scenario.calculate.exception;

/**
 * @author vire
 * @description: 错误类型
 * @date : 2022/6/16  10:27
 * @Company: vire
 */
public enum AntennaErrorType implements AntennaError {
    /**
     *  调用计算错误
     */
    ANTENNA_CALCULATE_ERROR(ANTENNA_CALCULATE_ERROR_CODE, "调用计算错误!"),
    /**
     * 天线文件不存在
     */
    ANTENNA_FILE_NOT_FUND_ERROR(ANTENNA_FILE_NOT_FUND_CODE,"天线文件不存在")
    ;

    private Integer code;
    private String msg;

    private AntennaErrorType(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
