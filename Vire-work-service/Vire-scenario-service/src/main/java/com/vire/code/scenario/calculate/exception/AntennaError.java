package com.vire.code.scenario.calculate.exception;

import com.vire.code.exception.ErrorType;

/**
 * @author vire
 * @description:
 * @date : 2022/6/16  10:33
 * @Company: vire
 */
public interface AntennaError extends ErrorType {
    /**
     * 远程调用GRPC 错误
     */
    Integer ANTENNA_CALCULATE_ERROR_CODE = 40000;

    /**
     * 天线文件不存在
     */
    Integer  ANTENNA_FILE_NOT_FUND_CODE= 40010;
}
