package com.vire.code.base.exception;

import com.vire.code.base.constants.BusinessCodeErrorType;
import com.vire.code.exception.BaseException;

/**
 * @author luohuanran@vire.cn
 * @date 2025/1/9 17:03
 */
public class ServiceWarnException extends BaseException {

    public ServiceWarnException(String message) {
        super(BusinessCodeErrorType.WARN, message);
    }
}
