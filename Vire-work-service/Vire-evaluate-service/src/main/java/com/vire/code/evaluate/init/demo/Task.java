/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.evaluate.init.demo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class Task {

    private String name;

    private String system;

    private int datasource;

    @JsonProperty(value = "metric_items")
    private List<String> metricItems;

    @JsonProperty(value = "dataset_file")
    private String datasetFile;

}
