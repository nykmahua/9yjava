package com.vire.code.scenario.calculate.exception;

import com.vire.code.exception.ErrorType;

/**
 * @author vire
 * @description:
 * @date : 2022/6/16  10:33
 * @Company: vire
 */
public interface CalculateError extends ErrorType {
    /**
     * 远程调用GRPC 错误
     */
    Integer CALCULATE_GRPC_SERVICE_ERROR_CODE = 30000;

    /**
     * 远程调用GRPC 计算错误
     */
    Integer CALCULATE_GRPC_SERVICE_STATUS_ERROR_CODE = 30010;

    /**
     * 执行exe文件出错
     */
    Integer EXECUTE_EXE_FILE_COMMAND_ERROR = 30011;

    /**
     * 关闭exe文件出错
     */
    Integer EXECUTE_EXE_FILE_CLOSE_COMMAND_ERROR = 30011;
}
