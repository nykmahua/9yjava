package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 9:17
 */
@Data
public class SimParamSettingVo {

    /**
     * 仿真时长
     */
    @ApiModelProperty(value = "仿真时长", required = false)
    private String endTime;


    /**
     * 是否设置仿真纪元时间
     */
    @ApiModelProperty(value = "是否设置仿真纪元时间", required = false)
    private Boolean startEpoch;

    /**
     * 仿真纪元 日
     */
    @ApiModelProperty(value = "仿真纪元 日", required = false)
    private Integer startEpochDay;

    /**
     * 仿真纪元 月
     */
    @ApiModelProperty(value = "仿真纪元 月", required = false)
    private Integer startEpochMonth;

    /**
     * 仿真纪元 年
     */
    @ApiModelProperty(value = "仿真纪元 年", required = false)
    private Integer startEpochYear;

    /**
     * 蒙特卡洛迭代迭代次数
     */
    @ApiModelProperty(value = "蒙特卡洛迭代迭代次数", required = false)
    private Integer finalRunNumber;

    /**
     * 是否启用蒙特卡洛迭代
     */
    @ApiModelProperty(value = "是否启用蒙特卡洛迭代", required = false)
    private Boolean isMonteCarlo;

    /**
     * 是否多线程
     */
    @ApiModelProperty(value = "是否多线程", required = false)
    private Boolean multiThread;

    /**
     * 线程数量
     */
    @ApiModelProperty(value = "线程数量", required = false)
    private Integer numberOfThreads;

    /**
     * 多线程更新时间间隔
     */
    @ApiModelProperty(value = "多线程更新时间间隔", required = false)
    private String multiThreadUpdateInterval;


    /**
     * 平台更新间隔系数
     */
    @ApiModelProperty(value = "平台更新间隔系数", required = false)
    private Integer platformUpdateMultiplier;

    /**
     * 传感器更新间隔
     */
    @ApiModelProperty(value = "传感器更新间隔", required = false)
    private Integer sensorUpdateMultiplier;

    /**
     * 传感器更新超时时间
     */
    @ApiModelProperty(value = "传感器更新超时时间", required = false)
    private String sensorUpdateBreakTime;

    /**
     * 进程优先级 低-low 正常-normal 略高-above_normal 高-high 实时-realtime
     */
    @ApiModelProperty(value = "进程优先级: 低-low 正常-normal 略高-above_normal 高-high 实时-realtime", required = false)
    private String processPriority;

    /**
     * 开始时间 日
     */
    @ApiModelProperty(value = "开始时间 日", required = false)
    private Integer startDay;

    /**
     * 开始时间 月
     */
    @ApiModelProperty(value = "开始时间 月", required = false)
    private Integer startMonth;
    /**
     * 开始时间 年
     */
    @ApiModelProperty(value = "开始时间 年", required = false)
    private Integer startYear;

    /**
     * 开始时间 时间
     */
    @ApiModelProperty(value = "开始时间 时间", required = false)
    private String startTime;

    /**
     * 开始时间 时间
     */
    @ApiModelProperty(value = "步长", required = false)
    private String frameTime;

}
