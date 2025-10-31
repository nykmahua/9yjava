package com.vire.code.base.utils;

import com.vire.code.entity.vo.Result;

import java.util.function.Supplier;

public class XResult {
    public static <T> T unwrap(Supplier<Result<T>> supplier, String errorMsg) {
        return ResultHandleUtil.handle(supplier, errorMsg);
    }
}
