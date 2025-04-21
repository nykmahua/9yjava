package com.vire.code.base.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/17 14:23
 */
public enum DASIMProSolution {

    SYSOpt(0, "SysOpt系统优化"),
    Sea(1, "Sea海"),
    Land(2, "Land陆"),
    Air(3, "Air空"),
    Space(4, "Space天"),
    Cyber(5, "Cyber网络"),
    Spectrum(6, "Spectrum电磁"),
    EW(7, "EW电子战"),
    EOIR(8, "EOIR光电红外"),
    ;

    private int num;
    private String code;

    public int getNum() {
        return num;
    }

    public String getCode() {
        return code;
    }

    DASIMProSolution(int num, String code) {
        this.num = num;
        this.code = code;
    }

    public static List<String> getNames(List<Integer> codes) {
        List<String> resultList = new ArrayList<>();
        for (DASIMProSolution value: values()) {
            if (codes.contains(value.getNum())) {
                resultList.add(value.getCode());
            }
        }
        return resultList;
    }
}
