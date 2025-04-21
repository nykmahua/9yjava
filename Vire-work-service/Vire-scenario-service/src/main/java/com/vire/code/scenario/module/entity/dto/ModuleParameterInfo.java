package com.vire.code.scenario.module.entity.dto;

import lombok.Data;
import lombok.Getter;

import java.util.Map;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/11 11:34
 */
@Data
public class ModuleParameterInfo {
    private String belongTo;
    private String command;

    private String defaultUnit;
    private String defaultValue;
    private String description;

    private Map enumOptions;
    private String finalBelongTo;
    private Integer hasEdited;
    private Integer isAdvanced;
    private Boolean isInherited;
    private Boolean isVisible;

    private String label;
    private String level;
    private String name;
    private String type;
    private String unit;
    private String value;
    private String valueType;



    public String getLevel() {
        return Objects.isNull(level) ? "" : level;
    }

    public Boolean getIsVisible() {
        return isVisible;
    }
    public ModuleParameterInfo setIsVisible(Boolean visible) {
        isVisible = visible;
        return this;
    }

    public Boolean getIsInherited() {
        return isInherited;
    }
    public ModuleParameterInfo setIsInherited(Boolean inherited) {
        isInherited = inherited;
        return this;
    }


}
