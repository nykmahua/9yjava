package com.vire.code.evaluate.consts;


import com.vire.code.evaluate.exceptionhandler.EeServiceException;

public class IndicatorInfoType {
    public static final int BASIC = 0;//基础类型
    public static final int CUSTOM = 1;//自定义类型

    /**
     * 静态指标
     */
    public static final int STATIC = 0;
    /**
     * 动态指标
     */
    public static final int DYNAMIC = 1;


    public static int indicatorTypeValueOfName(String indicatorTypeName) {
        switch (indicatorTypeName) {
            case "静态指标":
                return STATIC;
            case "动态指标":
                return DYNAMIC;
            case "":
                throw new EeServiceException("数据类型名称不能为空");
            default:
                throw new EeServiceException("错误的指标类型名称:" + indicatorTypeName);
        }
    }
}
