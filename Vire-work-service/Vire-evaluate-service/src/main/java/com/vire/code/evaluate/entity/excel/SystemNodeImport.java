package com.vire.code.evaluate.entity.excel;

import com.vire.code.base.annotation.ExcelTitle;

import java.math.BigDecimal;

/**
 * <p>
 * excel导入指标体系
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024-07-29 14:56:46
 */
public class SystemNodeImport {
    @ExcelTitle(column = 0)
    private String level1Name;
    @ExcelTitle(column = 1)
    private String level2Name;
    @ExcelTitle(column = 2)
    private String level3Name;
    @ExcelTitle(column = 3)
    private String level4Name;
    @ExcelTitle(column = 4)
    private String level5Name;
    //---------------节点属性------------------------
    /**
     * 节点名称
     */
    @ExcelTitle(column = 5, name = "三级指标")
    private String nodeName;
    /**
     * 节点类型名称
     */
    @ExcelTitle(column = 6, name = "指标类型")
    private String indicatorTypeName;
    //-----------------节点json属性-----------------------
    /**
     * 数据类型名称
     */
    @ExcelTitle(column = 7, name = "数据类型")
    private String dataTypeName;
    /**
     * 正负相关性
     */
    @ExcelTitle(column = 8, name = "相关性")
    private String correlation;
    @ExcelTitle(column = 9, name = "目标值")
    private BigDecimal aimValue;
    @ExcelTitle(column = 10, name = "最小值")
    private BigDecimal min;
    @ExcelTitle(column = 11, name = "最大值")
    private BigDecimal max;
    /**
     * 算子名称
     */
    @ExcelTitle(column = 12, name = "关联算子")
    private String operatorName;

    //---------指标算子-------------------------------
    @ExcelTitle(column = 13, name = "公式")
    private String formula;


    @Override
    public String toString() {
        return "SystemNodeImport{" +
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

    public SystemNodeImport setLevel1Name(String level1Name) {
        this.level1Name = level1Name;
        return this;
    }

    public String getLevel2Name() {
        return level2Name;
    }

    public SystemNodeImport setLevel2Name(String level2Name) {
        this.level2Name = level2Name;
        return this;
    }

    public String getLevel3Name() {
        return level3Name;
    }

    public SystemNodeImport setLevel3Name(String level3Name) {
        this.level3Name = level3Name;
        return this;
    }

    public String getLevel4Name() {
        return level4Name;
    }

    public SystemNodeImport setLevel4Name(String level4Name) {
        this.level4Name = level4Name;
        return this;
    }

    public String getLevel5Name() {
        return level5Name;
    }

    public SystemNodeImport setLevel5Name(String level5Name) {
        this.level5Name = level5Name;
        return this;
    }

    public String getNodeName() {
        return nodeName;
    }

    public SystemNodeImport setNodeName(String nodeName) {
        this.nodeName = nodeName;
        return this;
    }

    public String getIndicatorTypeName() {
        return indicatorTypeName;
    }

    public SystemNodeImport setIndicatorTypeName(String indicatorTypeName) {
        this.indicatorTypeName = indicatorTypeName;
        return this;
    }

    public String getDataTypeName() {
        return dataTypeName;
    }

    public SystemNodeImport setDataTypeName(String dataTypeName) {
        this.dataTypeName = dataTypeName;
        return this;
    }

    public String getCorrelation() {
        return correlation;
    }

    public SystemNodeImport setCorrelation(String correlation) {
        this.correlation = correlation;
        return this;
    }

    public BigDecimal getAimValue() {
        return aimValue;
    }

    public SystemNodeImport setAimValue(BigDecimal aimValue) {
        this.aimValue = aimValue;
        return this;
    }

    public BigDecimal getMin() {
        return min;
    }

    public SystemNodeImport setMin(BigDecimal min) {
        this.min = min;
        return this;
    }

    public BigDecimal getMax() {
        return max;
    }

    public SystemNodeImport setMax(BigDecimal max) {
        this.max = max;
        return this;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public SystemNodeImport setOperatorName(String operatorName) {
        this.operatorName = operatorName;
        return this;
    }

    public String getFormula() {
        return formula;
    }

    public SystemNodeImport setFormula(String formula) {
        this.formula = formula;
        return this;
    }
}
