package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ScenarioLinkJsonBean {

    /**
     * 链路类型选择
     */
    private String label;

    /**
     * 链路编辑
     */
    private List<Map<String,String>> linkTableData;

    /**
     * 平台配置
     */
    private List<Map<String,String>> platTableData;



}
