package com.vire.code.evaluate.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 11:15
 */
@Getter
@RefreshScope
@Component
public class ConfigValue {
    @Value("${indicatorDefaultOperatorId:1}")
    private Integer indicatorDefaultOperatorId;

    @Value("${segmentNumByFormula:100}")
    private Integer segmentNumByFormula;

    @Value("${segmentFormulaData:list.avg(value)}")
    private String segmentFormulaData;
    @Value("${segmentFormulaTime:list.avg(value)}")
    private String segmentFormulaTime;
    //从名称中读取权重配置
    @Value("${excelImportNodeNameWeightRegular:\\[(\\d+\\.?\\d*)\\]$}")
    private String excelImportNodeNameWeightRegular;

}
