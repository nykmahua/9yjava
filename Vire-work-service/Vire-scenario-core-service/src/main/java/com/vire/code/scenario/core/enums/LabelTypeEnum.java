package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 前端显示类型枚举
 */
@Getter
@AllArgsConstructor
public enum LabelTypeEnum {

    TEXT("TEXT","单行输入框"),
    INTEGER("INTEGER","整数"),
    DECIMAL("DECIMAL","小数"),
    SELECT("SELECT","下拉框"),
    RADIO("RADIO","单选框"),
    CHECKBOX("CHECKBOX","多选框"),
    DATE("DATE","日期框"),
    TIME("TIME","时间框"),
    DATETIME("DATETIME","日期时间框"),
    SWITCH("SWITCH","选择框"),
    TEXTAREA("TEXTAREA","文本域"),
    LIST("LIST","列表")
    ;

    private final String name;

    private final String description;

}
