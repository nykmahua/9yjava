package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ModelFileTreeGetResponse {

    @ApiModelProperty(value = "文件树")
    private List<ModelFileTreeNode> tree;

    @Data
    public static class ModelFileTreeNode {
        @ApiModelProperty(value = "名称")
        private String name;
        @ApiModelProperty(value = "路径")
        private String path;
        @ApiModelProperty(value = "是否为目录")
        private boolean directory;
        @ApiModelProperty(value = "子文件/目录")
        private List<ModelFileTreeNode> children;
    }

}
