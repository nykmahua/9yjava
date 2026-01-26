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

package com.vire.code.scenario.core.agent;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DefaultScenarioAgentTest {

    @Test
    void generate() {
        ClientConfig config = new ClientConfig();
        config.setEndpoint("http://127.0.0.1:11434");
        config.setModel("qwen-1.5b");
        Assertions.assertDoesNotThrow(() -> {
            DefaultScenarioAgent agent = new DefaultScenarioAgent(config);
            ScenarioAction action = agent.generate("创建一架F35飞机，规划一条从北京到上海的航路，仿真时间为5小时，生成仿真事件");
            Assertions.assertNotNull(action);
        });
    }

}