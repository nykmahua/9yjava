package com.vire.code.evaluate.entity.excel;

import java.math.BigDecimal;

/**
 * <p>
 * excel导出指标体系
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024-07-29 14:56:46
 */
public class SystemNodeExport {
    private String level1Name;
    private String level2Name;
    private String level3Name;
    private String level4Name;
    private String level5Name;
    //---------------节点属性------------------------
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 节点类型名称
     */
    private String indicatorTypeName;
    //-----------------节点json属性-----------------------
    /**
     * 数据类型名称
     */
    private String dataTypeName;
    /**
     * 正负相关性
     */
    private String correlation;
    private BigDecimal aimValue;
    private BigDecimal min;
    private BigDecimal max;
    /**
     * 算子名称
     */
    private String operatorName;

    //---------指标算子-------------------------------
    private String formula;



    @Override
    public String toString() {
        return "SystemNodeExport{" +
                "level1Name='" + level1Name + '\'' +
                ", level2Name='" + level2Name + '\'' +
                ", level3Name='" + level3Name + '\'' +
                ", level4Name='" + level4Name + '\'' +
                ", level5Name='" + level5Name + '\'' +
                ", nodeName='" + nodeName + '\'' +
                ", indicatorTypeName='" + indicatorTypeName + '\'' +
                ", dataTypeName='" + dataTypeName + '\'' +
                ", correlation=" + correlation +
                ", aimValue='" + aimValue + '\'' +
                ", min='" + min + '\'' +
                ", max='" + max + '\'' +
                ", operatorName='" + operatorName + '\'' +
                ", formula='" + formula + '\'' +
                '}';
    }

    public String getLevel1Name() {
        return level1Name;
    }

    public SystemNodeExport setLevel1Name(String level1Name) {
        this.level1Name = level1Name;
        return this;
    }

    public String getLevel2Name() {
        return level2Name;
    }

    public SystemNodeExport setLevel2Name(String level2Name) {
        this.level2Name = level2Name;
        return this;
    }

    public String getLevel3Name() {
        return level3Name;
    }

    public SystemNodeExport setLevel3Name(String level3Name) {
        this.level3Name = level3Name;
        return this;
    }

    public String getLevel4Name() {
        return level4Name;
    }

    public SystemNodeExport setLevel4Name(String level4Name) {
        this.level4Name = level4Name;
        return this;
    }

    public String getLevel5Name() {
        return level5Name;
    }

    public SystemNodeExport setLevel5Name(String level5Name) {
        this.level5Name = level5Name;
        return this;
    }

    public String getNodeName() {
        return nodeName;
    }

    public SystemNodeExport setNodeName(String nodeName) {
        this.nodeName = nodeName;
        return this;
    }

    public String getIndicatorTypeName() {
        return indicatorTypeName;
    }

    public SystemNodeExport setIndicatorTypeName(String indicatorTypeName) {
        this.indicatorTypeName = indicatorTypeName;
        return this;
    }

    public String getDataTypeName() {
        return dataTypeName;
    }

    public SystemNodeExport setDataTypeName(String dataTypeName) {
        this.dataTypeName = dataTypeName;
        return this;
    }

    public String getCorrelation() {
        return correlation;
    }

    public SystemNodeExport setCorrelation(String correlation) {
        this.correlation = correlation;
        return this;
    }

    public BigDecimal getAimValue() {
        return aimValue;
    }

    public SystemNodeExport setAimValue(BigDecimal aimValue) {
        this.aimValue = aimValue;
        return this;
    }

    public BigDecimal getMin() {
        return min;
    }

    public SystemNodeExport setMin(BigDecimal min) {
        this.min = min;
        return this;
    }

    public BigDecimal getMax() {
        return max;
    }

    public SystemNodeExport setMax(BigDecimal max) {
        this.max = max;
        return this;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public SystemNodeExport setOperatorName(String operatorName) {
        this.operatorName = operatorName;
        return this;
    }

    public String getFormula() {
        return formula;
    }

    public SystemNodeExport setFormula(String formula) {
        this.formula = formula;
        return this;
    }
}
