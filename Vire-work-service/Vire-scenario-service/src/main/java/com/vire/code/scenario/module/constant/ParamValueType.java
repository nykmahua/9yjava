package com.vire.code.scenario.module.constant;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/6 19:08
 */
public interface ParamValueType {

    String SELF_BOOL = "self_Bool";
    String ENUM = "enum";

    Set<String> SINGLE_VALUE_TYPE = new HashSet<>(Arrays.asList(SELF_BOOL, ENUM));
}
