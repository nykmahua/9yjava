package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.List;

@ApiModel(value = "OperationDataReportVO", description = "操作数据统计")
public class OperationDataReportVO {

    @ApiModelProperty(value = "操作数据统计")
    private List<OperationDataItemVO> operationDataStatistics = new ArrayList<>();

    @ApiModelProperty(value = "误操作数据统计")
    private List<OperationDataItemVO> misoperationDataStatistics = new ArrayList<>();

    public List<OperationDataItemVO> getOperationDataStatistics() {
        return operationDataStatistics;
    }

    public void setOperationDataStatistics(List<OperationDataItemVO> operationDataStatistics) {
        this.operationDataStatistics = operationDataStatistics;
    }

    public List<OperationDataItemVO> getMisoperationDataStatistics() {
        return misoperationDataStatistics;
    }

    public void setMisoperationDataStatistics(List<OperationDataItemVO> misoperationDataStatistics) {
        this.misoperationDataStatistics = misoperationDataStatistics;
    }
}
