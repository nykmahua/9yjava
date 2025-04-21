package com.vire.code.base.utils;

import com.alibaba.fastjson.JSON;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:53
 */
public class ResultHandleUtil {

    private static final Logger log = LoggerFactory.getLogger(ResultHandleUtil.class);

    public static <T> T handle(Supplier<Result<T>> supplier, String errorMessage) {
        try {
            Result<T> tResult = supplier.get();
            if (tResult.isFail()) {
                log.error(errorMessage + ", resp:{}", JSON.toJSONString(tResult));
                throw new ServiceException(errorMessage + ", " + tResult.getMsg());
            }
            return tResult.getData();
        } catch (Exception e) {
            log.error(errorMessage, e);
            throw new ServiceException(errorMessage);
        }
    }
}
