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

import lombok.Data;

import java.util.List;

@Data
public class MetricSystem {

    private String name;

    private String group;

    private List<Node> nodes;

    @Data
    public static class Node {

        private Integer id;

        private Integer parentId;

        private String name;

        private Double weight;

        private Integer weightType;

        private List<Node> children;

    }

}
