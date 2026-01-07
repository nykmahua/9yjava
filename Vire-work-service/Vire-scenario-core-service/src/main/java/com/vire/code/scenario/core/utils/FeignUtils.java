package com.vire.code.scenario.core.utils;

import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;

import java.util.function.Supplier;

public class FeignUtils {

    public static void validateSuccess(Result<?> result) {
        validateSuccess(result,"远程服务调用失败");
    }

    public static void validateSuccess(Result<?> result,String errorMessage) {
        if (result.getCode() != 1) {
            throw new ServiceException(errorMessage);
        }
    }

    public static <T> T invokeAndGetData(Supplier<Result<T>> supplier,String errorMessage) {
        Result<T> result = supplier.get();
        validateSuccess(result,errorMessage);
        return result.getData();
    }
}
