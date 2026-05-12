package com.vire.code.behavior.entity.vo.v2.behavior.file;

import lombok.Data;

@Data
public class BehaviorScriptFileConvertVO {

    private Long id;

    private Long parentId;

    private String name;

    private String direction;

    private String script;
}
