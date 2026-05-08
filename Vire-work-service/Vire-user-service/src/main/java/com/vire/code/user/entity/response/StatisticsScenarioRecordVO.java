package com.vire.code.user.entity.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value = "统计想定记录VO")
@Data
public class StatisticsScenarioRecordVO {

    @ApiModelProperty(value = "想定操作总数")
    private Integer scenarioOperationTotal;

    private List<ScenarioOperationVO> scenarioOperationList;

    @Data
    public static class ScenarioOperationVO {

        @ApiModelProperty(value = "想定名称")
        private String scenarioName;

        @ApiModelProperty(value = "操作次数")
        private Integer operationNum;
    }

}
