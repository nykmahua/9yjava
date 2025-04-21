package com.vire.code.scenario.module.entity.vo;

import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/22 10:25
 */
@Data
public class ModelParseAggVo {
    private String randomId;
    private List<ModelParseInfoVo> infos;
}
