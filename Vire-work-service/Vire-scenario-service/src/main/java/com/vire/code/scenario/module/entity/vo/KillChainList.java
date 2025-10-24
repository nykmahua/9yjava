package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class KillChainList {

    @ApiModelProperty(value = "杀伤链列表")
    private List<KillChain> chains;

    public void addChain(KillChain chain) {
        if (chains == null) {
            chains = new ArrayList<>();
        }
        chains.add(chain);
    }

}
