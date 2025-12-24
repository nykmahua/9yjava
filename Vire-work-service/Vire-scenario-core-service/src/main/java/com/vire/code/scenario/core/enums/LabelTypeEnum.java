package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 前端显示类型枚举
 */
@Getter
@AllArgsConstructor
public enum LabelTypeEnum {

    TEXT("TEXT","单行输入框","string"),
    INTEGER("INTEGER","整数",""),
    DECIMAL("DECIMAL","小数","double"),
    SELECT("SELECT","下拉框","enum"),
    RADIO("RADIO","单选框",""),
    CHECKBOX("CHECKBOX","多选框",""),
    DATE("DATE","日期框",""),
    TIME("TIME","时间框",""),
    DATETIME("DATETIME","日期时间框",""),
    SWITCH("SWITCH","选择框","self_Bool"),
    TEXTAREA("TEXTAREA","文本域",""),
    LIST("LIST","列表","")
    ;

    /**
     * 保存至数据库类型
     */
    private final String name;

    /**
     * 描述
     */
    private final String description;

    /**
     * 映射返回给前端类型
     */
    private final String type;

    public static String getType(String labelType) {
        for (LabelTypeEnum value : values()) {
            if (value.getName().equals(labelType)) {
                return value.getType();
            }
        }
        return null;
    }
}
