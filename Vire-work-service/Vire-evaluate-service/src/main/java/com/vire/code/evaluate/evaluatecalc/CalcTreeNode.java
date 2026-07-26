package com.vire.code.evaluate.evaluatecalc;

import com.vire.code.evaluate.consts.enums.IndicatorEvaluateResultLevelEnum;
import com.vire.code.evaluate.entity.dto.IndicatorSystemNodeFullDto;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.entity.dto.SystemNodePropertiesDto;
import com.vire.code.evaluate.entity.model.IndicatorEvaluationRecord;
import com.vire.code.evaluate.entity.model.IndicatorSystemDataSetConfig;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <p>
 * 树形结构层级计算
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 16:02
 */
public abstract class CalcTreeNode {

    /**
     * 指标评估结果
     */
    protected IndicatorEvaluationRecord result;
    /**
     * 节点ID
     */
    protected Integer nodeId;
    /**
     * 父节点ID
     */
    protected Integer parentNodeId;
    /**
     * 数据集ID
     */
    protected IndicatorSystemDataSetConfig dataSetConfig;
    /**
     * 指标体系节点数据
     */
    protected IndicatorSystemNodeFullDto nodeFullDto;
    /**
     * 子节点
     */
    List<CalcTreeNode> children = new ArrayList<>();


    public CalcTreeNode(IndicatorSystemNodeFullDto node, IndicatorSystemDataSetConfig dataSetConfig) {
        this.nodeId = node.getId();
        this.parentNodeId = node.getParentId();
        this.nodeFullDto = node;
        this.dataSetConfig = dataSetConfig;
    }

    public Integer getNodeId() {
        return nodeId;
    }

    public Integer getParentNodeId() {
        return parentNodeId;
    }

    public void addChild(CalcTreeNode child) {
        children.add(child);
    }

    public abstract double call(Integer recordId, Double weight, ArrayList<IndicatorEvaluationRecord> indicatorEvaluationRecords);

    /**
     * 生成指标评估记录
     */
    protected IndicatorEvaluationRecord generateRecord(Integer recordId, double v, Double weight) {
        IndicatorEvaluationRecord record = new IndicatorEvaluationRecord();
        record.setRecordId(recordId);
        record.setIndicatorNodeId(nodeFullDto.getId());
        //读取目标值
        Double aimValue = Optional.ofNullable(nodeFullDto)
                .map(IndicatorSystemNodeFullDto::getPropertiesDto)
                .map(SystemNodePropertiesDto::getAimValue)
                .map(BigDecimal::doubleValue)
                .orElse(1D);
        // 2026.07.25 满分修改为100
        aimValue = 100D;
        record.setAimValue(aimValue);
        record.setEvaluateValue(v);
        //指标等级标准
        record.setResultLevel(getResultLevel(aimValue, v).getValue());
        record.setWeight(weight);
        //敏感度
        double sensitive = v * weight;

        // 限制小数精度
        DecimalFormat df = new DecimalFormat("0.00");
        record.setSensitive(Double.parseDouble(df.format(sensitive)));
        return record;
    }

    protected IndicatorEvaluateResultLevelEnum getResultLevel(double aimValue, double v) {
        //从0到目标值平均分为4等份
        double segment = aimValue / 4;
        int level = (int) Math.floor(Math.max(v, 0) / segment);
        level = Math.max(0, level);
        level = Math.min(3, level);
        switch (level) {
            case 0:
                return IndicatorEvaluateResultLevelEnum.UNQUALIFIED;
            case 1:
                return IndicatorEvaluateResultLevelEnum.QUALIFIED;
            case 2:
                return IndicatorEvaluateResultLevelEnum.GOOD;
            case 3:
                return IndicatorEvaluateResultLevelEnum.EXCELLENT;
            default:
                throw new EeServiceException("等级错误");
        }
    }

    /**
     * 校验数据绑定
     */
    public final void verifyTree() {
        verify();
        for (CalcTreeNode child : children) {
            child.verifyTree();
        }
    }

    protected abstract void verify();
}
