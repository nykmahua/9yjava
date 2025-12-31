package com.vire.code.scenario.core.entity.vo.scenario.scenario.config;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SimulationGeneralSettingVO {

    @ApiModelProperty(value = "仿真时长")
    private String endTime;

    private Integer finalRunNumber;

    @ApiModelProperty(value = "仿真步长")
    private String frameTime;

    private Boolean isMonterCarlo;

    @ApiModelProperty(value = "是否启用仿真线程")
    private Boolean multiThread;

    @ApiModelProperty(value = "多线程更新时间")
    private String multiThreadUpdateInterval;

    private Integer numberOfThreads;

    @ApiModelProperty(value = "平台更新间隔")
    private BigDecimal platformUpdateMultiplier;

    private String processPriority;

    @ApiModelProperty(value = "传感器更新超时时间")
    private String sensorUpdateBreakTime;

    @ApiModelProperty(value = "传感器更新间隔")
    private BigDecimal sensorUpdateMultiplier;

    private Integer startDay;

    private Integer startEpoch;

    private Integer startEpochDay;

    private Integer startEpochMonth;

    private Integer startEpochYear;

    private Integer startMonth;

    private String startTime;

    private Integer startYear;
}
