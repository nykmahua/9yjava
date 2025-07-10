package com.vire.code.evaluate.entity.xml;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.vire.code.evaluate.consts.IndicatorDefault;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;
import java.util.Map;
import java.util.Objects;

/**
 * 指标信息导出项
 */
@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"name", "description", "level", "type", "indicatorType", "dataType", "relativeOperatorName"})
public class IndicatorInfoExport {
    // 指标名称
    private String name;
    // 指标描述
    private String description;
    // 指标层级 一级指标、二级指标、三级指标
    private String level;
    // 基础指标、自定义指标
    private String type;
    // 静态指标、动态指标
    private String indicatorType;
    // 数据属性
    private String dataType;
    // 关联算法名称
    private String relativeOperatorName;

    public void from(IndicatorInfo indicatorInfo, Map<Integer, OperatorInfo> operatorInfoMap) {
        this.name = indicatorInfo.getName();
        this.description = indicatorInfo.getDescription();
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
        switch (indicatorInfo.getType()) {
            case IndicatorInfoType.BASIC:
                this.type = "基础指标";
                break;
            case IndicatorInfoType.CUSTOM:
                this.type = "自定义指标";
                break;
            default:
                this.type = indicatorInfo.getType() + "";
                break;
        }

        if (Objects.nonNull(indicatorInfo.getIndicatorType())) {
            switch (indicatorInfo.getIndicatorType()) {
                case IndicatorInfoType.DYNAMIC:
                    this.indicatorType = "动态指标";
                    break;
                case IndicatorInfoType.STATIC:
                    this.indicatorType = "静态指标";
                    break;
                default:
                    this.indicatorType = indicatorInfo.getIndicatorType() + "";
                    break;
            }
        }

        if (IndicatorLevel.LEVEL3 == indicatorInfo.getLevel()) {
            Map properties = JSONUtil.toBean(IndicatorDefault.DEFAULT_PROPERTIES, Map.class);
            String dataProperties = indicatorInfo.getDataProperties();
            int dataTypeTmp;
            if (StringUtils.isNotEmpty(dataProperties)) {
                properties.putAll(JSONUtil.toBean(dataProperties, Map.class));
            }
            try {
                dataTypeTmp = (int) properties.get("type");
                switch (dataTypeTmp) {
                    case 1:
                        this.dataType = "double";
                        break;
                    case 2:
                        this.dataType = "int";
                        break;
                    default:
                        this.dataType = "double";
                        break;
                }
            } catch (Exception e) {
                this.dataType = properties.get("type").toString();
            }
        }

        // 算子的名称
        if (Objects.nonNull(indicatorInfo.getIndicatorOperatorId())) {
            OperatorInfo operatorInfo = operatorInfoMap.get(indicatorInfo.getIndicatorOperatorId());
            this.relativeOperatorName = operatorInfo.getName();
        }
    }

    public IndicatorInfo to(Map<String, OperatorInfo> operatorInfoMap) {
        IndicatorInfo indicatorInfo = new IndicatorInfo();
        indicatorInfo.setName(this.name);
        indicatorInfo.setDescription(this.description);

        if (StringUtils.isEmpty(this.level)) {
            throw new ServiceException("指标的类型不能为空");
        }
        int targetLevel;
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
                throw new ServiceException("指标的层级无法识别，可选择范围值[一级指标, 二级指标, 三级指标]");
        }
        indicatorInfo.setLevel(targetLevel);

        if (StringUtils.isEmpty(this.type)) {
            throw new ServiceException("指标的类型不能为空，可选范围值[自定义指标, 基础指标]");
        }
        int targetType;
        switch (this.type) {
            case "自定义指标":
                targetType = IndicatorInfoType.CUSTOM;
                break;
            case "基础指标":
                targetType = IndicatorInfoType.BASIC;
                break;
            default:
                throw new ServiceException("无法识别指标的类型，可填值范围[自定义指标, 基础指标]");
        }
        indicatorInfo.setType(targetType);

        if (IndicatorLevel.LEVEL3 == indicatorInfo.getLevel()) {
            Integer indicatorType;
            if (StringUtils.isEmpty(this.indicatorType)) {
                indicatorType = null;
//                throw new ServiceException("指标的类型不能为空, " + this.name + ",可选范围值[静态指标, 动态指标]");
            } else {
                switch (this.indicatorType) {
                    case "静态指标":
                        indicatorType = IndicatorInfoType.STATIC;
                        break;
                    case "动态指标":
                        indicatorType = IndicatorInfoType.DYNAMIC;
                        break;
                    default:
                        throw new ServiceException("指标的类型无法识别, " + this.name + ", 可填值范围[静态指标, 动态指标]");
                }
            }

            indicatorInfo.setIndicatorType(indicatorType);

            OperatorInfo operatorInfo = operatorInfoMap.get(this.relativeOperatorName);
            if (Objects.isNull(operatorInfo)) {
                throw new ServiceException("未找到指标关联的算子, " + this.name + ", " + this.relativeOperatorName);
            }
            indicatorInfo.setIndicatorOperatorId(operatorInfo.getId());

            Map properties = JSONUtil.toBean(IndicatorDefault.DEFAULT_PROPERTIES, Map.class);
            int dataTypeTmp;
            String dataType = this.dataType;
            if (StringUtils.isEmpty(dataType)) {
                dataTypeTmp = (int) properties.get("type");
//                throw new ServiceException("三级指标的数据类型不能为空, 可填值范围[double, int]");
            } else {
                switch (dataType) {
                    case "double":
                        dataTypeTmp = 1;
                        break;
                    case "int":
                        dataTypeTmp = 2;
                        break;
                    default:
                        throw new ServiceException("无法识别的三级指标数据类型, 可填值范围[double, int]");
                }
            }
            properties.put("type", dataTypeTmp);
            indicatorInfo.setDataProperties(JSON.toJSONString(properties));
        }
        return indicatorInfo;
    }
}
