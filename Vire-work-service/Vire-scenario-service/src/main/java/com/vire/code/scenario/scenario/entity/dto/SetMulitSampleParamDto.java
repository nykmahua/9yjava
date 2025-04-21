package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/6 16:16
 */
@Data
public class SetMulitSampleParamDto {
    private String platName;
    private List<Param> paramList;

    @Data
    static public class Param{
        private String varName;
        private String oriName;
    }


}
