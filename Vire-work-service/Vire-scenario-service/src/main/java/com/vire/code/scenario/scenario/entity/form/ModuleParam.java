package com.vire.code.scenario.scenario.entity.form;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("SXD_MODULE_PARAM")
@Data
public class ModuleParam {
    private String name;
    private String label;
    private String valueType;
    private String nativeValueType;
    private String defaultUnit;
    private String description;
    private String valueLower;
    private String valueUpper;
    private String classification;
    private String module;
    private String moduleType;
    private String packageModule;
    private String paraModuleType;
}
