package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.scenario.scenario.entity.model.DistributedSimulationConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class DSConfigVo {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "DIS配置")
    private DistributedSimulationConfig.DisInterface disInterface;

    @ApiModelProperty(value = "XIO配置")
    private DistributedSimulationConfig.XioInterface xioInterface;

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "启动文件")
    private String startupFile;

    @ApiModelProperty(value = "仿真节点")
    private List<DSNodeVo> nodes;

}
