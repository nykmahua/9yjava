package com.vire.code.scenario.core.entity.vo.scenario.chain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 指挥链表Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-17 15:01:36
 */
@Data
@ApiModel(value = "ChainCommandListVO", description = "指挥链列表VO类")
public class ScenarioCommandChainListVO {

    @ApiModelProperty(value = "指挥链ID")
    private Long id;

    @ApiModelProperty(value = "指挥链名称")
    private String commandChainName;

    private List<CommandChain> subChains;


    @Data
    public static class CommandChain {

        private String rootName;

        private List<Platform> platformList;
    }

    @Data
    public static class Platform {

        @ApiModelProperty(value = "指挥官ID")
        private Long commander;

        @ApiModelProperty(value = "指挥官")
        private String platformCommander;

        @ApiModelProperty(value = "平台ID")
        private Long platformId;

        @ApiModelProperty(value = "平台名称")
        private String platformName;

        @ApiModelProperty(value = "阵营")
        private String side;

    }

}
