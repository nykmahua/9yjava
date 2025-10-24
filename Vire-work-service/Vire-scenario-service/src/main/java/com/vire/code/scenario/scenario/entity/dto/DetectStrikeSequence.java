package com.vire.code.scenario.scenario.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
public class DetectStrikeSequence {

    @ApiModelProperty("目标")
    private Map<String, List<Source>> targets = new LinkedHashMap<>();

    public void addSequence(String aTarget, String aSource, String action, double beginTime, double endTime) {
        Sequence sequence = new Sequence();
        sequence.setAction(action);
        sequence.setBeginTime(beginTime);
        sequence.setEndTime(endTime);
        addSequence(aTarget, aSource, sequence);
    }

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

        double earliesBeginTime = source.earliesBeginTime;
        double beginTime = aSequence.getBeginTime();
        source.setEarliesBeginTime(Math.max(beginTime, earliesBeginTime));

        sequences.add(aSequence);
        source.setSequences(sequences);
        targets.put(aTarget, sources);
    }

    public void sortSources() {
        for (String key : targets.keySet()) {
            List<Source> sources = targets.get(key);
            sources.sort((o1, o2) -> {
                double o1BeginTime = o1.getEarliesBeginTime();
                double o2BeginTime = o2.getEarliesBeginTime();
                if (o1BeginTime < o2BeginTime) {
                    return 1;
                } else if (o1BeginTime > o2BeginTime) {
                    return -1;
                }
                return 0;
            });
        }
    }

    @Data
    public static class Source {
        @ApiModelProperty("源平台")
        private String source;
        @ApiModelProperty
        @JsonIgnore
        private double earliesBeginTime;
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
