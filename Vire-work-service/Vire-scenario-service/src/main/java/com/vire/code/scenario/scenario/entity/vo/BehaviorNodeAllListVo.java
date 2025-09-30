package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/28 9:07
 */
@Data
public class BehaviorNodeAllListVo {
    private String name;
    private String chineseName;
    private List<Param> scriptVariable = new ArrayList<>();

    @Data
    static public class Param {
        @ApiModelProperty("变量名称")
        private String varName;
        @ApiModelProperty("变量值")
        private String varValue;
        @ApiModelProperty("变量类型")
        private String varType;
        @ApiModelProperty("变量中文名")
        private String varChineseName;
        @ApiModelProperty("变量注释")
        private String varComment;
    }
}
