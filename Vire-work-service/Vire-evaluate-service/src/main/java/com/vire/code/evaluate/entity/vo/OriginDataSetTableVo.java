package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "OriginDataSetTable", description = "原始数据项数据表格")
public class OriginDataSetTableVo {
    private List<String> headers;
    private List<List<String>> values;
    private long total;
}
