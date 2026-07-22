package com.vire.code.evaluate.entity.vo;

import lombok.Data;

import java.util.List;

@Data
public class IndicatorClassExportVo {

    /**
     * 分类名称
     */
    private String className;

    /**
     * 体系列表
     */
    private List<IndicatorSystemExportVo> systemVoList;

}
