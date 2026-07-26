package com.vire.code.evaluate.entity.vo;

import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.entity.model.WeightAllocation;
import lombok.Data;

import java.util.List;

@Data
public class IndicatorSystemExportVo {

    /**
     * 体系名称
     */
    private String name;

    /**
     * 体系节点
     */
    private List<IndicatorSystemNode> systemNodes;

    /**
     * 指标集合
     */
    private List<IndicatorInfoVo> indicatorInfoVoList;

    /**
     * 元数据集合
     */
    private List<DataItemInfo> dataItemInfos;

    /**
     * 权重
     */
    private List<WeightAllocation> weightAllocations;

    /**
     * 算子
     */
    private List<OperatorInfo> operatorInfos;

}
