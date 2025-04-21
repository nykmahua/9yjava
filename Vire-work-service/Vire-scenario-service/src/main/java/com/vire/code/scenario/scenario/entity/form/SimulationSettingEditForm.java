package com.vire.code.scenario.scenario.entity.form;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.vire.code.exception.ServiceException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * <p>
 * 仿真配置表 编辑表单对象
 * </p>
 *
 * @author lmj@vire.cn
 * @since 2024-08-16 11:01:00
 */
@Data
@ApiModel(value = "仿真配置表编辑表单对象", description = "仿真配置表编辑表单")
public class SimulationSettingEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;
    /**
     * 是否记录仿真过程数据（aer文件）
     */
    @ApiModelProperty(value = "是否记录仿真过程数据（aer文件）", required = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean eventPipe = true;

    /**
     * 是否记录仿真事件（evt文件）
     */
    @ApiModelProperty(value = "是否记录仿真事件（evt文件）", required = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean eventOutput = true;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间", required = false)
    private String startTime;

    //特殊序列化
    @JsonGetter("startDate")
    public String getStartDateJson() {
        try {
            String date = startTime == null ? "" : startTime.split(" ")[0];
            if (StringUtils.isEmpty(date)) {
                return "";
            }
            DateTimeFormatter from = DateTimeFormatter.ofPattern("yyyy/MM/dd");
            DateTimeFormatter to = DateTimeFormatter.ofPattern("MMM dd yyyy", Locale.ENGLISH);
            LocalDate parse = LocalDate.parse(date, from);
            return StrUtil.lowerFirst(parse.format(to));
        } catch (Exception e) {
            throw new ServiceException("日期格式错误");
        }
    }

    //特殊序列化
    @JsonGetter("startTime")
    public String getStartTimeJson() {
        return StringUtils.isEmpty(startTime) ? "" : startTime.split(" ")[1];
    }

    /**
     * 仿真时长
     */
    @ApiModelProperty(value = "仿真时长", required = false)
    private String endTime;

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
