package com.vire.code.base.enums;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 14:06
 */
public enum DeployEnvEnum {
    SINGLE(0, "单机版"),
    CONTAINER(1, "容器版"),
    ;
    private int num;
    private String code;

    public int getNum() {
        return num;
    }

    public String getCode() {
        return code;
    }

    DeployEnvEnum(int num, String code) {
        this.num = num;
        this.code = code;
    }

    public static Integer getNum(String code) {
        for (DeployEnvEnum applicationEnum : values()) {
            if (applicationEnum.getCode().equals(code)) {
                return applicationEnum.getNum();
            }
        }
        return null;
    }

    public static DeployEnvEnum of(Integer num) {
        for (DeployEnvEnum applicationEnum : values()) {
            if (applicationEnum.getNum() == num) {
                return applicationEnum;
            }
        }
        return null;
    }
}
