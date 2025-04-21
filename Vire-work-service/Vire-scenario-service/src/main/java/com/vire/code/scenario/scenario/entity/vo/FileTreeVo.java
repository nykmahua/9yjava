package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/19 17:24
 */
@Data
public class FileTreeVo {
    private String path;
    private String name;
    private String content;
    private boolean isDir;
    @ApiModelProperty("是否可被修改")
    private boolean canModify;
    @JsonIgnore
    private FileTreeVo parent;
    private List<FileTreeVo> children = new ArrayList<>();


    public boolean getIsDir() {
        return isDir;
    }

    public void setIsDir(boolean dir) {
        isDir = dir;
    }

    @Override
    public String toString() {
        return "FileTreeVo{" +
                "path='" + path + '\'' +
                ", name='" + name + '\'' +
                ", content='" + content + '\'' +
                ", isDir=" + isDir +
                ", canModify=" + canModify +
                ", children=" + children +
                '}';
    }
}
