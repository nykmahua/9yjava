package com.vire.code.scenario.calculate.exception;

import com.vire.code.exception.ErrorType;

/**
 * @author vire
 * @description:
 * @date : 2022/6/16  10:33
 * @Company: vire
 */
public interface CoverageError extends ErrorType {
    /**
     * 远程调用GRPC 错误
     */
    Integer COVERAGE_CALCULATE_ERROR_CODE = 50000;

}
