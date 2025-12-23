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

    private String chainName;

    private List<Chain> subChains;


    @Data
    public static class Chain {

        private String rootName;

        private List<Platform> platList;
    }

    @Data
    public static class Platform {

        private String platCommander;

        @ApiModelProperty(value = "平台名称")
        private String platName;

        @ApiModelProperty(value = "阵营")
        private String side;

    }

}
