package com.vire.code.evaluate.entity.xml;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.entity.model.WeightAllocation;
import com.vire.code.evaluate.entity.vo.IndicatorEvaluationRecordVo;
import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"name", "level", "evaluateValue", "aimValue", "resultLevel", "weight", "sensitive", "indicatorName", "operationName", "weights", "children"})
public class IndicatorEvaluationRecordExport {

    /**
     * 指标体系节点名称
     */
    @XmlElement(name = "节点名称")
    private String name;

    /**
     * 指标体系节点名称
     */
    private String level;

    /**
     * 评估值
     */
    private Double evaluateValue;

    /**
     * 目标值
     */
    private Double aimValue;

    /**
     * 评估指标等级
     */
    private String resultLevel;

    /**
     * 指标权重
     */
    private Double weight;

    /**
     * 指标灵敏度 权重乘以指标评估值
     */
    private Double sensitive;

    /**
     * 关联的指标项的名称
     */
    private String indicatorName;

    /**
     * 关联的算子名称
     */
    private String operationName;

    /**
     * 子节点
     */
    @XmlElementWrapper(name = "children")
    @XmlElement(name = "record")
    private List<IndicatorEvaluationRecordExport> children;

    @XmlElementWrapper(name = "weights")
    @XmlElement(name = "weight")
    private List<WeightInfoExport> weights;

    @Data
    public static class WeightInfoExport {
        private String nodeName;
        private double weight;
    }

    public void from(IndicatorEvaluationRecordVo record, Map<Integer, IndicatorSystemNode> systemNodeMap,
                     Map<Integer, IndicatorInfo> indicatorInfoMap,
                     Map<Integer, OperatorInfo> operatorInfoMap, Map<Integer, WeightAllocation> weightAllocationMap) {
        this.name = record.getIndicatorNodeName();
        switch (record.getIndicatorLevel()) {
            case IndicatorLevel.LEVEL1:
                this.level = "一级指标";
                break;
            case IndicatorLevel.LEVEL2:
                this.level = "二级指标";
                break;
            case IndicatorLevel.LEVEL3:
                this.level = "三级指标";
                break;
            default:
                this.level = record.getIndicatorLevel() + "";
                break;
        }
        this.evaluateValue = record.getEvaluateValue();
        this.aimValue = record.getAimValue();
        this.resultLevel = record.getResultLevelStr();
        this.weight = record.getWeight();
        this.sensitive = record.getSensitive();
        IndicatorSystemNode indicatorSystemNode = systemNodeMap.get(record.getIndicatorNodeId());
        this.indicatorName = indicatorInfoMap.get(indicatorSystemNode.getIndicatorId()).getName();
        this.operationName = operatorInfoMap.get(indicatorSystemNode.getOperatorId()).getName();

        if (Objects.nonNull(indicatorSystemNode.getWeightAllocationId())) {
            WeightAllocation weightAllocation = weightAllocationMap.get(indicatorSystemNode.getWeightAllocationId());
            String data = weightAllocation.getData();
            JSONArray dataVariables = JSON.parseArray(data);
            this.weights = new ArrayList<>();
            for (Object object : dataVariables) {
                WeightInfoExport weightInfoExport = new WeightInfoExport();
                JSONObject tmpJsonObj = (JSONObject) object;
                weightInfoExport.setNodeName(systemNodeMap.get(tmpJsonObj.getInteger("nodeId")).getName());
                weightInfoExport.setWeight(tmpJsonObj.getDouble("weight"));
                this.weights.add(weightInfoExport);
            }
        }
    }
}
