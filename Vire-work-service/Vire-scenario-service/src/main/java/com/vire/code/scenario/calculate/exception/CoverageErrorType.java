package com.vire.code.scenario.calculate.exception;

/**
 * 链路错误信息
 *
 * @author vire
 * @date 2022/7/15 15:51
 */
public enum CoverageErrorType implements CoverageError {
    /**
     *  调用计算错误
     */
    COVERAGE_CALCULATE_ERROR(COVERAGE_CALCULATE_ERROR_CODE, "调用计算错误!"),
    ;

    private Integer code;
    private String msg;

    private CoverageErrorType(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    @Override
    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
