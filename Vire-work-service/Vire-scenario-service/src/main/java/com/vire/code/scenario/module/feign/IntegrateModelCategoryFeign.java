package com.vire.code.scenario.module.feign;

import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/13 9:05
 */
@Data
public class IntegrateModelCategoryFeign {
    /**
     * 第三级分类
     */
    private String name;
    /**
     * 第二级分类
     */
    private String category;
    /**
     * 第一级分类
     */
    private String type;

    private String version;

    private Integer lawfulValidateStatus;
    private Integer descriptionFileValidateStatus;
    private Integer interfaceValidateStatus;


    public boolean isOk() {
        return Integer.valueOf(1).equals(lawfulValidateStatus)
                && Integer.valueOf(1).equals(descriptionFileValidateStatus)
                && Integer.valueOf(1).equals(interfaceValidateStatus);
    }
}
