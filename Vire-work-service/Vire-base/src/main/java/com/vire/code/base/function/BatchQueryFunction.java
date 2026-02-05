package com.vire.code.base.function;

import java.util.List;

public interface BatchQueryFunction<T> {

    List<T> query(int pageNum, int pageSize);
}
