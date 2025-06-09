package com.vire.code.base.feign.entity.vo.frequency;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 基因特性信息,GAChromosome
 *
 * @author tangfeihong
 * @date 2022/8/31 11:14
 */
@ApiModel("用频方案基因信息VO实体")
public class GeneticChromosomeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 适应度
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("Fitness")
    @ApiModelProperty("适应度")
    private Integer fitness;

    /**
     * 染色体信息
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("Chromosome")
    @ApiModelProperty("染色体信息")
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
