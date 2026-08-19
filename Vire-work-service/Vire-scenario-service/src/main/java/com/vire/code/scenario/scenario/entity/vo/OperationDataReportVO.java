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

    @ApiModelProperty(value = "操作数据总条数")
    private long operationDataTotal;

    @ApiModelProperty(value = "误操作数据总条数")
    private long misoperationDataTotal;

    @ApiModelProperty(value = "操作数据当前页")
    private int operationPageNum;

    @ApiModelProperty(value = "误操作数据当前页")
    private int misoperationPageNum;

    @ApiModelProperty(value = "每页条数")
    private int pageSize;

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

    public long getOperationDataTotal() {
        return operationDataTotal;
    }

    public void setOperationDataTotal(long operationDataTotal) {
        this.operationDataTotal = operationDataTotal;
    }

    public long getMisoperationDataTotal() {
        return misoperationDataTotal;
    }

    public void setMisoperationDataTotal(long misoperationDataTotal) {
        this.misoperationDataTotal = misoperationDataTotal;
    }

    public int getOperationPageNum() {
        return operationPageNum;
    }

    public void setOperationPageNum(int operationPageNum) {
        this.operationPageNum = operationPageNum;
    }

    public int getMisoperationPageNum() {
        return misoperationPageNum;
    }

    public void setMisoperationPageNum(int misoperationPageNum) {
        this.misoperationPageNum = misoperationPageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
