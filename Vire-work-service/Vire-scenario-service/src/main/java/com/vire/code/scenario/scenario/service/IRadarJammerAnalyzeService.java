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

package com.vire.code.scenario.scenario.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.form.RadarJammerStrengthCalRequest;
import com.vire.code.scenario.scenario.entity.form.RadarJammerStrengthCalResponse;

public interface IRadarJammerAnalyzeService {

    JsonNode getRadarOrJamCoverList(String scenarioEditId);

    RadarJammerStrengthCalResponse calStrength(RadarJammerStrengthCalRequest request);

}
