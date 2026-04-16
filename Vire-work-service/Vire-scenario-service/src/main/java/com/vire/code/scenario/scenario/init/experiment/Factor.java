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

package com.vire.code.scenario.scenario.init.experiment;

import com.vire.code.scenario.scenario.enums.experiment.FactorType;
import lombok.Data;

import java.util.Map;

@Data
public class Factor {

    private String name;

    private String pathName;

    private String nameZh;

    private FactorType type;

    private Map<String, Object> design;

}
