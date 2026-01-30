package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/7 16:10
 */
@Data
public class MultiSimpleParamDto {

    private List<MacroParam> macroParam;
    private List<PlatParamObj> platParam = new ArrayList<>();

    @Data
    public static class MacroParam {
        private String macroName;
    }

    @Data
    public static class PlatParamObj {
        private String platName;
        private List<PlatParam> platParam = new ArrayList<>();
        private List<CommParamObj> sensor = new ArrayList<>();
        private List<CommParamObj> comm = new ArrayList<>();
    }

    @Data
    public static class PlatParam {
        private String paraName;
        private String paraUnit;
    }

    @Data
    public static class CommParamObj {
        private String componentName;
        private ComponentParam componentParam;
    }

    @Data
    public static class ComponentParam {
        private List<PlatParam> transmitter;
        private List<PlatParam> receiver;
    }

}
