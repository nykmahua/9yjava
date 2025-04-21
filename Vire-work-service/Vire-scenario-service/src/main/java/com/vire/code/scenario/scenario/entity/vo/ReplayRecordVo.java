package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vire.code.scenario.scenario.entity.dto.ReplayFileInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 8:38
 */
@Data
@ApiModel(value = "回放记录信息")
public class ReplayRecordVo {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "回放记录名称")
    private String name;

    @ApiModelProperty(value = "想定名称")
    private String groupName;

    @ApiModelProperty(value = "试验方案名称")
    private String experimentName;

    @ApiModelProperty(value = "导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actionTime;

    @ApiModelProperty(value = "文件列表")
    private List<ReplayFileInfoDto> fileList;

    private Integer state;

}
