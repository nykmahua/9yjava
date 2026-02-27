package com.vire.code.evaluate.evaluatecalc;

import cn.hutool.core.lang.Assert;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.entity.dto.IndicatorSystemNodeFullDto;
import com.vire.code.evaluate.entity.model.IndicatorEvaluationRecord;
import com.vire.code.evaluate.entity.model.IndicatorSystemDataSetConfig;
import com.vire.code.evaluate.entity.vo.WeightAllocationVo;
import com.vire.code.evaluate.entity.vo.WeightItemVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 树形计算中，一二级节点，使用权重计算
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 11:28
 */
@Slf4j
public class WeightTreeNode extends CalcTreeNode {

    List<WeightItemVo> weightItemVos;

    @Override
    public double call(Integer recordId, Double weight, ArrayList<IndicatorEvaluationRecord> indicatorEvaluationRecords) {
        if (weightItemVos == null || weightItemVos.size() != children.size()) {
            throw new EeServiceException("权重与节点数不匹配");
        }

        //权重按子节点排序，并转为权重数组
        double[] childrenWeights = weightItemVos.stream()
                .sorted((a, b) -> {
                    int indexA = -1;
                    int indexB = -1;
                    for (int i = 0; i < children.size(); i++) {
                        if (a.getNodeId().equals(children.get(i).getNodeId())) {
                            indexA = i;
                        } else if (b.getNodeId().equals(children.get(i).getNodeId())) {
                            indexB = i;
                        }
                    }
                    return indexA - indexB;
                }).mapToDouble(e -> e.getWeight().doubleValue())
                .toArray();

        //计算子级结果
        double[] res = new double[children.size()];
        for (int i = 0; i < res.length; i++) {
            CalcTreeNode calcTreeNode = children.get(i);
            double call = calcTreeNode.call(recordId, childrenWeights[i], indicatorEvaluationRecords);
            res[i] = call;
        }

        double v = calcWeight(childrenWeights, res);

        //生成指标评估结果
        IndicatorEvaluationRecord record = generateRecord(recordId, v, weight);
        Double evaluateValue = record.getEvaluateValue();
        BigDecimal bd = new BigDecimal(evaluateValue);
        bd = bd.setScale(6, RoundingMode.HALF_UP);
        evaluateValue = bd.doubleValue();
        record.setEvaluateValue(evaluateValue);

        indicatorEvaluationRecords.add(record);
        log.info("节点`{}`计算结果：{}", nodeFullDto.getName(), v);
        return v;
    }


    protected void verify() {
        Integer level = nodeFullDto.getIndicatorInfoDto().getLevel();
        if (level != IndicatorLevel.LEVEL3 && children.size() == 0) {
            throw new EeServiceException("叶子节点必须是三级指标");
        }
        WeightAllocationVo weightAllocationVo = nodeFullDto.getWeightAllocationVo();
        if (weightAllocationVo == null) {
            throw new EeServiceException("节点(" + nodeFullDto.getName() + ")无权重配置");
        }
        weightItemVos = weightAllocationVo.getDataVo();
        if (weightItemVos == null || weightItemVos.size() != children.size()) {
            throw new EeServiceException("权重与节点数不匹配");
        }
    }


    /**
     * 按权重计算值
     *
     * @param weight 权重
     * @param res    子节点计算结果
     * @return 计算结果
     */
    private double calcWeight(double[] weight, double[] res) {
        //按权重计算出结果
        RealMatrix resMatrix = new Array2DRowRealMatrix(res).transpose();
        RealMatrix weightMatrix = new Array2DRowRealMatrix(weight);
        RealMatrix multiply = resMatrix.multiply(weightMatrix);
        //验证只有唯一的数值
        Assert.isTrue(multiply.isSquare() && multiply.getColumnDimension() == 1);
        return multiply.getData()[0][0];
    }

    public WeightTreeNode(IndicatorSystemNodeFullDto node, IndicatorSystemDataSetConfig config) {
        super(node, config);
    }


}
