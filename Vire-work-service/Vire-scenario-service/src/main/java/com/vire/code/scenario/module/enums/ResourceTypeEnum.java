package com.vire.code.scenario.module.enums;

import java.util.Arrays;
import java.util.List;

/**
 * 资源库的资源类型
 *
 * @author liaojc
 * @date 2024/4/11 15:08
 */
public enum ResourceTypeEnum {
    THREE_DIMENSION_MODEL(1, "三维模型"),

    TWO_DIMENSION_IMAGE(2, "二维资源"),
    LITERATURE(3, "文献"),
    USER_UPLOADED_MATERIALS(4, "用户上传资料"),

    ;

    private final Integer code;
    private final String msg;

    ResourceTypeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public static List<Integer> commonResources() {
        return Arrays.asList(THREE_DIMENSION_MODEL.code, TWO_DIMENSION_IMAGE.code);
    }

    public static List<Integer> encryptResources() {
        return Arrays.asList(LITERATURE.code, USER_UPLOADED_MATERIALS.code);
    }
}
