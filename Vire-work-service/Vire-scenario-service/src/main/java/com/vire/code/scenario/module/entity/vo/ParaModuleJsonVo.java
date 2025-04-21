package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/7 10:46
 */
@Data
public class ParaModuleJsonVo {

    private Long moduleId;
    /**
     * json字段
     */
    @JsonRawValue
    private String detail;
    @JsonFormat(pattern = "yyyy/MM/dd")
    private LocalDateTime createdTime;
    @JsonFormat(pattern = "yyyy/MM/dd")
    private LocalDateTime updatedTime;
    private String createdBy;
    private String updatedBy;

    @ApiModelProperty(value = "基本信息")
    private ParaModuleVo baseInfo;

}
