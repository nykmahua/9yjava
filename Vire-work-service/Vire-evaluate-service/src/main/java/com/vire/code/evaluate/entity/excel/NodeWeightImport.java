package com.vire.code.evaluate.entity.excel;

import com.vire.code.base.annotation.ExcelTitle;

/**
 * 指标节点excel导入权重
 * @author limeijin@vire.cn
 * @since 2024/8/1 14:32
 */
public class NodeWeightImport {
    @ExcelTitle(column = 0, name = "节点名称")
    private String parentNodeName;
    @ExcelTitle(column = 1, name = "子节点名称")
    private String nodeName;
    @ExcelTitle(column = 2, name = "权重")
    private String weight;

    public String getParentNodeName() {
        return parentNodeName;
    }

    public NodeWeightImport setParentNodeName(String parentNodeName) {
        this.parentNodeName = parentNodeName;
        return this;
    }

    public String getNodeName() {
        return nodeName;
    }

    public NodeWeightImport setNodeName(String nodeName) {
        this.nodeName = nodeName;
        return this;
    }

    public String getWeight() {
        return weight;
    }

    public NodeWeightImport setWeight(String weight) {
        this.weight = weight;
        return this;
    }
}
