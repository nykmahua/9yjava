package com.vire.code.base.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;


public class LambdaQueryWrapperUtil{


    public static <T> LambdaQueryWrapper<T> likeIgnoreCase(LambdaQueryWrapper<T> wrapper, String fieldName,String val) {
        if (StrUtils.isBlank(val)) {
            return wrapper;
        }
        val = val.toLowerCase();
        return wrapper.apply("LOWER("+ fieldName +") LIKE '%'||{1}||'%'",fieldName,val);
    }
}
