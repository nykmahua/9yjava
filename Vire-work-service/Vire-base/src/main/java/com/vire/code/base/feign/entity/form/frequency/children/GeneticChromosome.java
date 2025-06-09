package com.vire.code.base.feign.entity.form.frequency.children;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 基因特性信息,GAChromosome
 *
 * @author tangfeihong
 * @date 2022/8/31 11:14
 */
public class GeneticChromosome implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 适应度
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_fitness")
    private Integer fitness;

    /**
     * 染色体信息
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_chromosome")
    private List<Integer> chromosome;

    public Integer getFitness() {
        return fitness;
    }

    public void setFitness(Integer fitness) {
        this.fitness = fitness;
    }

    public List<Integer> getChromosome() {
        return chromosome;
    }

    public void setChromosome(List<Integer> chromosome) {
        this.chromosome = chromosome;
    }
}
