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

package com.vire.code.scenario.core.agent.clients.ollama;

import com.vire.code.scenario.core.util.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class OllamaClientTest {

    private static String promptTemplate;

    @BeforeAll
    static void setUp() {
        promptTemplate = TestUtil.readString("prompts/scenario-prompt.md");
    }

    @Test
    void generate() {
        OllamaClient aiClient = new OllamaClient("http://127.0.0.1:11434", "qwen-1.5b");
        String prompt = promptTemplate.replaceAll("@USER_INPUT@", "创建一架F35飞机，规划一条从北京到上海的航路");
        OllamaGenerateResponse response = aiClient.generate(prompt);
        Assertions.assertNotNull(response);
    }

}