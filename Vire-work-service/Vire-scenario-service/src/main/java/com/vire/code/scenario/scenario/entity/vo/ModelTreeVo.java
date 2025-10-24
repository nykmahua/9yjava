package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

@Data
public class ModelTreeVo {
    private Long id;
    private String name;
    private Type type;
    private String uniqueId;
    @JsonIgnore
    private String parent;
    private List<ModelTreeVo> children;

    public enum Type {
        CATEGORY,
        WSF_TYPE,
        COMPONENT
    }
}
