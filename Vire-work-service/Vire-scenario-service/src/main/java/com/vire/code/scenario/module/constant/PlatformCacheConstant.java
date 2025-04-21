package com.vire.code.scenario.module.constant;

import com.vire.code.exception.ErrorType;
import com.vire.code.exception.ServiceException;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/26 15:40
 */
public interface PlatformCacheConstant {

    /**
     * 平台缓存失效，平台未处于编辑状态中
     */
    Integer CACHE_INVALID = 31001;

    ErrorType CACHE_INVALID_ERROR_TYPE = new ErrorType() {
        @Override
        public Integer getCode() {
            return CACHE_INVALID;
        }

        @Override
        public String getMsg() {
            return null;
        }
    };

    static ServiceException genException(String errorMessage) {
        return new ServiceException(CACHE_INVALID_ERROR_TYPE, errorMessage);
    }
}
