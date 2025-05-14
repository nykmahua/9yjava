package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 13:45
 */
@Data
public class SaveSimulationDataCsvZipPara {
    @NotNull(message = "想定id不能为空")
    @ApiModelProperty(value = "想定id", required = true)
    private Long scenarioId;

    @NotNull(message = "启动文件不能为空")
    @ApiModelProperty(value = "启动文件", required = true)
    private String startupFile;

    @NotNull(message = "开始时间不能为空")
    @ApiModelProperty(value = "开始时间", required = true)
    private Long startTime;

    @NotNull(message = "结束时间不能为空")
    @ApiModelProperty(value = "结束时间", required = true)
    private Long endTime;

    @ApiModelProperty(value = "用户ID", required = false)
    private Long userId;

    @NotNull(message = "指标压缩文件不能为空")
    @ApiModelProperty(value = "指标压缩文件", required = true)
    private MultipartFile file;
}
