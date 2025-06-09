package com.vire.code.base.feign.entity.form.frequency.children;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * 遗传信息参数
 *
 * @author tangfeihong
 * @date 2022/8/30 19:00
 */
public class GeneticParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否选择为三阶一型
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_interModuleType_31")
    private Boolean interModuleType31;


    /**
     * 是否选择为三阶二型
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_interModuleType_32")
    private Boolean interModuleType32;


    /**
     * 是否选择为五阶一型
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_interModuleType_51")
    private Boolean interModuleType51;


    /**
     * 是否选择为五阶二型
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_interModuleType_52")
    private Boolean interModuleType52;


    /**
     * 是否选择交调干扰
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_crossInterference")
    private Boolean crossInterference;


    /**
     * 迭代次数
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_iterations")
    private Integer iterations;


    /**
     * 种群个数
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_numberOfPopulation")
    private Integer numberOfPopulation;


    /**
     * 优良个数
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_superiorPopulationNumber")
    private Integer superiorPopulationNumber;


    /**
     * 交叉概率
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_crossoverProbability")
    private Double crossoverProbability;


    /**
     * 变异概率
     *
     * @author tangfeihong
     * @date 2022/8/30 19:02
     */
    @JsonProperty("_mutationProbability")
    private Double mutationProbability;

    public Boolean getInterModuleType31() {
        return interModuleType31;
    }

    public void setInterModuleType31(Boolean interModuleType31) {
        this.interModuleType31 = interModuleType31;
    }

    public Boolean getInterModuleType32() {
        return interModuleType32;
    }

    public void setInterModuleType32(Boolean interModuleType32) {
        this.interModuleType32 = interModuleType32;
    }

    public Boolean getInterModuleType51() {
        return interModuleType51;
    }

    public void setInterModuleType51(Boolean interModuleType51) {
        this.interModuleType51 = interModuleType51;
    }

    public Boolean getInterModuleType52() {
        return interModuleType52;
    }

    public void setInterModuleType52(Boolean interModuleType52) {
        this.interModuleType52 = interModuleType52;
    }

    public Boolean getCrossInterference() {
        return crossInterference;
    }

    public void setCrossInterference(Boolean crossInterference) {
        this.crossInterference = crossInterference;
    }

    public Integer getIterations() {
        return iterations;
    }

    public void setIterations(Integer iterations) {
        this.iterations = iterations;
    }

    public Integer getNumberOfPopulation() {
        return numberOfPopulation;
    }

    public void setNumberOfPopulation(Integer numberOfPopulation) {
        this.numberOfPopulation = numberOfPopulation;
    }

    public Integer getSuperiorPopulationNumber() {
        return superiorPopulationNumber;
    }

    public void setSuperiorPopulationNumber(Integer superiorPopulationNumber) {
        this.superiorPopulationNumber = superiorPopulationNumber;
    }

    public Double getCrossoverProbability() {
        return crossoverProbability;
    }

    public void setCrossoverProbability(Double crossoverProbability) {
        this.crossoverProbability = crossoverProbability;
    }

    public Double getMutationProbability() {
        return mutationProbability;
    }

    public void setMutationProbability(Double mutationProbability) {
        this.mutationProbability = mutationProbability;
    }
}
