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

    @ApiModelProperty(value = "文件ID")
    private Long id;

    @ApiModelProperty(value = "是否目录")
    private Boolean directory;

    @ApiModelProperty(value = "文件名")
    private String fileName;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "完整路径")
    private String fullPath;

    @ApiModelProperty(value = "子级")
    private List<WSFScript> children = new ArrayList<>();

    @ApiModelProperty(value = "排序")
    private Integer sort;

    public static WSFScript buildDir(String dirName, int sort) {
        WSFScript wsfScript = new WSFScript();
        wsfScript.setDirectory(Boolean.TRUE);
        wsfScript.setFileName(dirName);
        wsfScript.setSort(sort);
        return wsfScript;
    }

    public void addChildren(WSFScript wsfScript) {
        children.add(wsfScript);
    }

    public static WSFScript buildFile(String fileName,String script,Integer sort) {
        WSFScript wsfScript = new WSFScript();
        wsfScript.setDirectory(Boolean.FALSE);
        wsfScript.setFileName(fileName);
        wsfScript.setScript(script);
        wsfScript.setSort(sort);
        return wsfScript;
    }
}
