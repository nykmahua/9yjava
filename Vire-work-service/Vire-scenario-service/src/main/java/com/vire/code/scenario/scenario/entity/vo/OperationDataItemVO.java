package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "OperationDataItemVO", description = "操作数据项")
public class OperationDataItemVO {

    @ApiModelProperty(value = "操作数据类型")
    private String operationType;

    @ApiModelProperty(value = "操作时间")
    private String operationTime;

    @ApiModelProperty(value = "分数")
    private String score;

    public OperationDataItemVO() {
    }

    public OperationDataItemVO(String operationType, String operationTime, String score) {
        this.operationType = operationType;
        this.operationTime = operationTime;
        this.score = score;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(String operationTime) {
        this.operationTime = operationTime;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }
}
