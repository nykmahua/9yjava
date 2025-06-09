package com.vire.code.scenario.calculate.exception;

import com.vire.code.scenario.calculate.exception.CalculateError;

/**
 * @author vire
 * @description: 错误类型
 * @date : 2022/6/16  10:27
 * @Company: vire
 */
public enum CalculateErrorType implements CalculateError {
    /**
     *  远程调用错误
     */
    CALCULATE_GRPC_SERVICE_ERROR(CALCULATE_GRPC_SERVICE_ERROR_CODE, "远程调用GRPC错误!"),

    /**
     * 从Redis中获取引擎节点配置信息失败
     */
    CALCULATE_GRPC_SERVICE_STATUS_ERROR(CALCULATE_GRPC_SERVICE_STATUS_ERROR_CODE, "计算错误!"),

    /**
     * 启动调用exe文件失败
     */
    EXECUTE_EXE_FILE_COMMAND_FAIL_ERROR(EXECUTE_EXE_FILE_COMMAND_ERROR, "调用exe文件失败"),

    /**
     * 关闭容器时关闭进程失败
     */
    EXCUTE_EXE_FILE_COMMAND_CLOSE_FAIL_ERROR(EXECUTE_EXE_FILE_CLOSE_COMMAND_ERROR, "main.exe或AlgorithmService.exe关闭失败"),
    ;


    private Integer code;
    private String msg;

    private CalculateErrorType(Integer code, String msg) {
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
