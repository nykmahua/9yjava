package com.vire.code.base.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/17 14:23
 */
public enum DASIMCloudSolution {

    // 模型开发工具可用
    DASIM_Builder(1, "Builder"),
    // 网络
    DASIM_Cyber(2, "Cyber"),
    // 电磁
    DASIM_Spectrum(3, "Spectrum"),
    // AI
    DASIM_AI(4, "AI"),
    ;

    private int num;
    private String code;

    public int getNum() {
        return num;
    }

    public String getCode() {
        return code;
    }

    DASIMCloudSolution(int num, String code) {
        this.num = num;
        this.code = code;
    }

    public static List<String> getNames(List<Integer> codes) {
        List<String> resultList = new ArrayList<>();
        for (DASIMCloudSolution value: values()) {
            if (codes.contains(value.getNum())) {
                resultList.add(value.getCode());
            }
        }
        return resultList;
    }
}
