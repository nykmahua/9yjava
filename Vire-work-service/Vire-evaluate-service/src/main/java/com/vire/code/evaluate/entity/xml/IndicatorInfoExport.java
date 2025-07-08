package com.vire.code.evaluate.entity.xml;

import cn.hutool.json.JSONUtil;
import com.vire.code.evaluate.consts.IndicatorDefault;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.OperatorInfo;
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

        // 算子的名称
        if (Objects.nonNull(indicatorInfo.getIndicatorOperatorId())) {
            OperatorInfo operatorInfo = operatorInfoMap.get(indicatorInfo.getIndicatorOperatorId());
            this.relativeOperatorName = operatorInfo.getName();
        }
    }
}
