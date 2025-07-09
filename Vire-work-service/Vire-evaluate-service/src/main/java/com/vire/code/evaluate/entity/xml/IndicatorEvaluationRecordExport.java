package com.vire.code.evaluate.entity.xml;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.evaluate.consts.IndicatorDefault;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.entity.model.WeightAllocation;
import com.vire.code.evaluate.entity.vo.IndicatorEvaluationRecordVo;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"name",
        "evaluateValue", "aimValue",
        "type", "min", "max", "correlation",
        "resultLevel", "weight", "sensitive",
        "level", "indicatorName",
        "operationName",
        "weights", "children"})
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
     * 数据类型
     */
    @ApiModelProperty("数据类型,1double 2int")
    private String type;
    @ApiModelProperty("数据最小值")
    private Double min;
    @ApiModelProperty("数据最大值")
    private Double max;
    /**
     * 相关性
     */
    @ApiModelProperty("相关性 0正相关 1负相关")
    private String correlation;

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

        if (IndicatorLevel.LEVEL3 == record.getIndicatorLevel()) {
            Map properties = JSONUtil.toBean(IndicatorDefault.DEFAULT_PROPERTIES, Map.class);
            String dataProperties = indicatorSystemNode.getProperties();
            int dataTypeTmp;
            if (StringUtils.isNotEmpty(dataProperties)) {
                properties.putAll(JSONUtil.toBean(dataProperties, Map.class));
            }
            try {
                dataTypeTmp = (int) properties.get("type");
                switch (dataTypeTmp) {
                    case 1:
                        this.type = "double";
                        break;
                    case 2:
                        this.type = "int";
                        break;
                    default:
                        this.type = "double";
                        break;
                }
            } catch (Exception e) {
                this.type = properties.get("type").toString();
            }
            Object minTmpObj = properties.get("min");
            if (Objects.nonNull(minTmpObj)) {
                try {
                    this.min = (double) minTmpObj;
                } catch (Exception e) {
                    this.min = null;
                }
            } else {
                this.min = null;
            }
            Object maxTmpObj = properties.get("max");
            if (Objects.nonNull(maxTmpObj)) {
                try {
                    this.max = (double) maxTmpObj;
                } catch (Exception e) {
                    this.max = null;
                }
            } else {
                this.max = null;
            }
            Object correlationTmpObj = properties.get("correlation");
            String targetCorrelation = "正相关";
            if (Objects.nonNull(correlationTmpObj)) {
                try {
                    if ((int) correlationTmpObj == 1) {
                        targetCorrelation = "负相关";
                    }
                } catch (Exception ignored) {
                }
            }
            this.correlation = targetCorrelation;
        }
    }
}
