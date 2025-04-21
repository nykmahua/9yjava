package com.vire.code.scenario.scenario.entity.vo;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * <p>
 * 仿真配置表 VO 实体类
 * </p>
 *
 * @author lmj@vire.cn
 * @since 2024-08-16 11:01:00
 */
@Data
@ApiModel(value = "仿真配置表Vo对象", description = "仿真配置表")
@Slf4j
public class SimulationSettingVo {

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long scenarioId;

    /**
     * 是否记录仿真过程数据（aer文件）
     */
    @ApiModelProperty(value = "是否记录仿真过程数据（aer文件）", required = false)
    private Boolean eventPipe;

    /**
     * 是否记录仿真事件（evt文件）
     */
    @ApiModelProperty(value = "是否记录仿真事件（evt文件）", required = false)
    private Boolean eventOutput;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间", required = false)
    private String startTime;

    /**
     * 仿真时长
     */
    @ApiModelProperty(value = "仿真时长", required = false)
    private String endTime;

    @JsonSetter("startTime")
    public void setStartTimeJson(String startTime) {
        if (StringUtils.isEmpty(this.startTime)) {
            this.startTime = startTime;
        } else {
            this.startTime = this.startTime + " " + startTime.trim();
        }
    }

    @JsonSetter("startDate")
    public void setStartDateJson(String startDate) {
        if (StringUtils.isEmpty(startDate)) {
            return;
        }
        try {
            //首字母转大写
            startDate = StrUtil.upperFirst(startDate.substring(0, 1)) + startDate.substring(1);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d yyyy", Locale.ENGLISH);
            LocalDate date = LocalDate.parse(startDate, formatter);
            DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH);
            this.startTime = date.format(formatter2) + (StringUtils.isEmpty(startTime) ? "" : (" " + startTime));
        } catch (Exception e) {
            log.error("想定配置中的开始日期格式错误：{}", startDate);
            this.startTime = "";
        }
    }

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
     * 帧时间
     */
    @ApiModelProperty(value = "帧时间", required = false)
    private String frameTime;

    /**
     * 实时仿真
     */
    @ApiModelProperty(value = "实时仿真", required = false)
    private Boolean realtime;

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
     * 蒙特卡洛相关的JSON结构体
     */
    @ApiModelProperty(value = "蒙特卡洛相关的JSON结构体", required = false)
    @JsonRawValue
    private String mtklJson;

}
