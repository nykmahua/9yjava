package com.vire.code.scenario.common.entity.vo;

import com.vire.code.scenario.scenario.utils.OptimismSelectUtil;
import lombok.Data;

@Data
public class RadarSearchVo {
    private OptimismSelectUtil.RadarSearchResult radar1;
    private OptimismSelectUtil.RadarSearchResult radar2;
}
