package com.vire.code.base.feign.entity.vo.frequency;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 用频方案分析计算VO实体
 *
 * @author tangfeihong
 * @date 2022/8/31 11:02
 */
@ApiModel("用频方案分析计算VO实体")
public class FrequencyAnalysisVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用频方案和基因信息
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("usagePlan")
    @ApiModelProperty("用频方案和基因信息")
    private List<FreqUsagePlanVo> usagePlan;

    /**
     * 基因特性信息
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @ApiModelProperty("基因特性信息")
    @JsonProperty("planInfo")
    private List<ChromosomeInformationVo> planInfo;

    /**
     * 用频方案和基因信息
     *
     * @author tangfeihong
     * @date 2022/8/31 11:06
     */
    @ApiModel("用频方案和基因信息VO实体")
    public static class FreqUsagePlanVo implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 用频方案名
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("PlanName")
        @ApiModelProperty("用频方案名")
        private String planName;

        /**
         * 用频方案基因信息
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("PlanInfo")
        @ApiModelProperty("用频方案基因信息")
        private GeneticChromosomeVo planInfo;

        public String getPlanName() {
            return planName;
        }

        public void setPlanName(String planName) {
            this.planName = planName;
        }

        public GeneticChromosomeVo getPlanInfo() {
            return planInfo;
        }

        public void setPlanInfo(GeneticChromosomeVo planInfo) {
            this.planInfo = planInfo;
        }
    }


    /**
     * 基因特性信息
     *
     * @author tangfeihong
     * @date 2022/8/31 11:06
     */
    @ApiModel("基因特性信息VO实体")
    public static class ChromosomeInformationVo implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 基因类型
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("Genetype")
        @ApiModelProperty("基因类型")
        private String genetype;

        /**
         * 频率
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("GroupFrequency")
        @ApiModelProperty("频率")
        private List<Integer> groupFrequency;

        /**
         * 名称，网内设备使用网络名
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("Name")
        @ApiModelProperty("名称，网内设备使用网络名")
        private String name;

        public String getGenetype() {
            return genetype;
        }

        public void setGenetype(String genetype) {
            this.genetype = genetype;
        }

        public List<Integer> getGroupFrequency() {
            return groupFrequency;
        }

        public void setGroupFrequency(List<Integer> groupFrequency) {
            this.groupFrequency = groupFrequency;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public List<FreqUsagePlanVo> getUsagePlan() {
        return usagePlan;
    }

    public void setUsagePlan(List<FreqUsagePlanVo> usagePlan) {
        this.usagePlan = usagePlan;
    }

    public List<ChromosomeInformationVo> getPlanInfo() {
        return planInfo;
    }

    public void setPlanInfo(List<ChromosomeInformationVo> planInfo) {
        this.planInfo = planInfo;
    }
}
