package com.vire.code.base.enums;

import java.util.Collections;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 14:06
 */
public enum ProductLimitEnum {
    // DASIM Pro基础版
    DASIM_PRO(1, "DASIM Pro基础版"),
    // VRNET 桌面版
    VRNET_WINDOWS(2, "VRNET 桌面版"),
    // VREM Pro
    VREM_PRO(3, "VREM Pro"),
    // VRLINK
    VRLINK(4, "VRLINK"),
    // TechArt
    TechArt(5, "TechArt"),
    // DASIM Cloud基础版
    DASIM_CLOUD(6, "DASIM Cloud基础版"),
    // ATSS禁用资源下载，禁用工程管理和脚本编辑
    DASIM_ATSS(7, "ATSS"),
    ;
    private int num;
    private String code;

    public int getNum() {
        return num;
    }

    public String getCode() {
        return code;
    }

    ProductLimitEnum(int num, String code) {
        this.num = num;
        this.code = code;
    }

    public static ProductLimitEnum valueOf(int num) {
        for (ProductLimitEnum applicationEnum : values()) {
            if (applicationEnum.getNum() == num) {
                return applicationEnum;
            }
        }
        return null;
    }

    public static String getCode(int num) {
        for (ProductLimitEnum applicationEnum : values()) {
            if (applicationEnum.getNum() == num) {
                return applicationEnum.getCode();
            }
        }
        return null;
    }

    public static List<String> getSolutionNames(int productLimit, List<Integer> codes) {
        if (DASIM_PRO.getNum() == productLimit) {
            return DASIMProSolution.getNames(codes);
        } else if (DASIM_CLOUD.getNum() == productLimit) {
            return DASIMCloudSolution.getNames(codes);
        } else {
            return Collections.emptyList();
        }
    }
}
