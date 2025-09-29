package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class DetectStrikeSequence {

    @ApiModelProperty("目标")
    private Map<String, List<Source>> targets = new HashMap<>();

    public void addSequence(String aTarget, String aSource, Sequence aSequence) {
        List<Source> sources = this.targets.get(aTarget);
        if (sources == null) {
            sources = new ArrayList<>();
        }

        Source source = null;
        for (Source s : sources) {
            if (StringUtils.equals(aSource, s.getSource())) {
                source = s;
            }
        }

        if (source == null) {
            source = new Source();
            source.setSource(aSource);
            sources.add(source);
        }

        List<Sequence> sequences = source.getSequences();
        if (sequences == null) {
            sequences = new ArrayList<>();
        }

        sequences.add(aSequence);
        source.setSequences(sequences);
        targets.put(aTarget, sources);
    }


    @Data
    public static class Source {
        @ApiModelProperty("源平台")
        private String source;
        @ApiModelProperty("序列")
        private List<Sequence> sequences;
    }

    @Data
    public static class Sequence {
        @ApiModelProperty("动作")
        private String action;
        @ApiModelProperty("开始时间")
        public double beginTime;
        @ApiModelProperty("结束时间")
        public double endTime;
    }

}
