package com.vire.code.base.enums;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 9:52
 */
public interface BaseEnum<T extends Enum<T>> {

    int getCode();

}
