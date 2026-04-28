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

package com.vire.code.scenario.scenario.utils;

import org.junit.jupiter.api.Test;

class GraphvizProUtilTest {

    @Test
    void exec() {
        GraphvizProUtil.GRAPHVIZ_PRO_HOME = "../../../../../dependencies/graphviz_pro";
        GraphvizProUtil.exec("../../example_graph.py", "../../strike.aer", "test.pdf");
    }

}