package com.vire.code.evaluate.entity.excel;

/**
 * 指标节点excel权重导出
 * @author limeijin@vire.cn
 * @since 2024/8/1 14:32
 */
public class NodeWeightExport {

    private String parentNodeName;
    private String nodeName;
    private String weight;

    public String getParentNodeName() {
        return parentNodeName;
    }

    public NodeWeightExport setParentNodeName(String parentNodeName) {
        this.parentNodeName = parentNodeName;
        return this;
    }

    public String getNodeName() {
        return nodeName;
    }

    public NodeWeightExport setNodeName(String nodeName) {
        this.nodeName = nodeName;
        return this;
    }

    public String getWeight() {
        return weight;
    }

    public NodeWeightExport setWeight(String weight) {
        this.weight = weight;
        return this;
    }
}
