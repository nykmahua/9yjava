package com.vire.code.evaluate.entity.xml;

import cn.hutool.core.collection.CollectionUtil;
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
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 指标体系节点树导出
 */
@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"name",
        "aimValue", "type", "min", "max", "correlation",
        "level", "indicatorName",
        "operationName",
        "weights", "children"})
public class IndicatorSystemNodeExport {

    /**
     * 指标体系节点名称
     */
    @XmlElement(name = "节点名称")
    private String name;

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
     * 反序列化需要根据level+指标项名称找到唯一的指标ID
     */
    private String level;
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
    private List<IndicatorSystemNodeExport> children;

    @XmlElementWrapper(name = "weights")
    @XmlElement(name = "weight")
    private List<WeightInfoExport> weights;

    public void from(IndicatorSystemNode indicatorSystemNode,
                     Map<Integer, IndicatorSystemNode> systemNodeMap,
                     Map<Integer, IndicatorInfo> indicatorInfoMap,
                     Map<Integer, OperatorInfo> operatorInfoMap,
                     Map<Integer, WeightAllocation> weightAllocationMap) {
        this.name = indicatorSystemNode.getName();
        IndicatorInfo indicatorInfo = indicatorInfoMap.get(indicatorSystemNode.getIndicatorId());
        this.indicatorName = indicatorInfo.getName();

        switch (indicatorInfo.getLevel()) {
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
                this.level = indicatorInfo.getLevel() + "";
                break;
        }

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

        Map properties = JSONUtil.toBean(IndicatorDefault.DEFAULT_PROPERTIES, Map.class);
        double targetAimValue = Double.parseDouble(properties.get("aimValue") + "");
        String dataProperties = indicatorSystemNode.getProperties();
        int dataTypeTmp;
        if (StringUtils.isNotEmpty(dataProperties)) {
            properties.putAll(JSONUtil.toBean(dataProperties, Map.class));
        }
        // 非三级指标的节点，不用展示以下属性
        if (IndicatorLevel.LEVEL3 == indicatorInfo.getLevel()) {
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

            Object aimValueTmpObj = properties.get("aimValue");
            if (Objects.nonNull(aimValueTmpObj)) {
                try {
                    targetAimValue = (double) aimValueTmpObj;
                } catch (Exception ignored) {
                }
            }
        }
        this.aimValue = targetAimValue;
    }

    public IndicatorSystemNode to(Integer indicatorSystemId, Map<String, IndicatorInfo> indicatorInfoMap, Map<String, OperatorInfo> operatorInfoMap) {
        IndicatorSystemNode indicatorSystemNode = new IndicatorSystemNode();
        indicatorSystemNode.setIndicatorSystemId(indicatorSystemId);
        indicatorSystemNode.setName(this.name);

        int targetLevel;
        if (StringUtils.isEmpty(this.level)) {
            throw new ServiceException("指标体系节点的层级不能为空, 可填值范围[一级指标, 二级指标,  三级指标]");
        }
        switch (this.level) {
            case "一级指标":
                targetLevel = 1;
                break;
            case "二级指标":
                targetLevel = 2;
                break;
            case "三级指标":
                targetLevel = 3;
                break;
            default:
                throw new ServiceException("指标体系节点的层级不能识别, 可填值范围[一级指标, 二级指标,  三级指标]");
        }

        Map properties = JSONUtil.toBean(IndicatorDefault.DEFAULT_PROPERTIES, Map.class);
        if (Objects.isNull(this.aimValue)) {
            throw new ServiceException("指标体系节点的目标值不能为空");
        }
        properties.put("aimValue", this.aimValue);
        if (IndicatorLevel.LEVEL3 == targetLevel) {
            String correlation = this.correlation;
            int corInt;
            if (StringUtils.isNotEmpty(correlation)) {
                if ("正相关".equals(correlation)) {
                    corInt = 0;
                } else if ("负相关".equals(correlation)) {
                    corInt = 1;
                } else {
                    throw new ServiceException("指标体系节点的相关性不能识别, 可填值范围[正相关, 负相关]");
                }
                properties.put("correlation", corInt);
            }
            String type = this.type;
            if (StringUtils.isNotEmpty(type)) {
                int dataTypeTmp;
                switch (type) {
                    case "double":
                        dataTypeTmp = 1;
                        break;
                    case "int":
                        dataTypeTmp = 2;
                        break;
                    default:
                        throw new ServiceException("指标体系节点的数据类型, 可填值范围[double, int]");
                }
                properties.put("type", dataTypeTmp);
            }
            Double max = this.max;
            if (Objects.nonNull(max)) {
                properties.put("max", max);
            }
            Double min = this.min;
            if (Objects.nonNull(max)) {
                properties.put("min", min);
            }
        }
        indicatorSystemNode.setProperties(JSON.toJSONString(properties));

        if (StringUtils.isEmpty(this.operationName)) {
            throw new ServiceException("指标体系节点的算子不能为空");
        }
        OperatorInfo operatorInfo = operatorInfoMap.get(this.operationName);
        if (Objects.isNull(operatorInfo)) {
            throw new ServiceException("指标体系节点的算子未找到, " + this.operationName);
        }
        indicatorSystemNode.setOperatorId(operatorInfo.getId());
        if (StringUtils.isEmpty(this.indicatorName)) {
            throw new ServiceException("指标体系节点的指标不能为空");
        }
        IndicatorInfo indicatorInfo = indicatorInfoMap.get(targetLevel + "$" + this.indicatorName);
        if (Objects.isNull(indicatorInfo)) {
            throw new ServiceException("指标体系节点的指标未找到, Level:" + this.level + ", indicatorName:" + this.indicatorName);
        }
        indicatorSystemNode.setIndicatorId(indicatorInfo.getId());

        // 权重分配数据
        List<WeightInfoExport> weights = this.weights;
        if (IndicatorLevel.LEVEL3 != targetLevel) {
            List<IndicatorSystemNodeExport> children = this.children;
            if (CollectionUtil.isNotEmpty(children) && CollectionUtil.isNotEmpty(weights)) {
                List<String> nameList = this.children.stream().map(IndicatorSystemNodeExport::getName).collect(Collectors.toList());
                List<String> nameList2 = this.weights.stream().map(WeightInfoExport::getNodeName).collect(Collectors.toList());
                if (nameList.size() != nameList2.size() || !nameList.containsAll(nameList2) || !nameList2.containsAll(nameList)) {
                    throw new ServiceException("指标体系节点对下属节点权重设置个数未对应, " + this.name);
                }
            }
        }
        // 权重节点ID在递归中处理
//        indicatorSystemNode.setWeightAllocationId();

        return indicatorSystemNode;
    }
}
