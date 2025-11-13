package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "EvaluationDataSetTableVo", description = "评估数据表格")
public class EvaluationDataSetTableVo {
    private List<String> headers;
    private List<List<Double>> values;
    private long total;
}
