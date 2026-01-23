package com.vire.code.base.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * WSF 脚本实体类 (用于返回前端预览)
 */
@Data
public class WSFScript {

    @ApiModelProperty(value = "是否目录")
    private Boolean directory;

    @ApiModelProperty(value = "文件名")
    private String fileName;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "子级")
    private List<WSFScript> children = new ArrayList<>();

    @ApiModelProperty(value = "排序")
    private Integer sort;

    public void addChildren(WSFScript wsfScript) {
        children.add(wsfScript);
    }
}
