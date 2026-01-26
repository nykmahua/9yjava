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

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.agent.clients.ollama.JsonUtil;
import com.vire.code.scenario.core.agent.clients.ollama.OllamaClient;
import com.vire.code.scenario.core.agent.clients.ollama.OllamaGenerateResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class DefaultScenarioAgent implements IScenarioAgent {

    private final OllamaClient ollamaClient;

    private final String promptTemplate;

    private final int maxRetry;

    public DefaultScenarioAgent(ClientConfig config) {
        ollamaClient = new OllamaClient(config.getEndpoint(), config.getModel());
        maxRetry = config.getMaxRetry();
        promptTemplate = loadPromptTemplate();
    }

    @Override
    public ScenarioAction generate(String prompt) {
        if (prompt == null || prompt.isEmpty()) {
            return null;
        }

        prompt = promptTemplate.replace("@USER_INPUT@", prompt);

        log.info("prompt = {}", prompt);

        int tryCount = 0;
        do {
            try {
                OllamaGenerateResponse response = ollamaClient.generate(prompt);
                String responseJson = normalize(response.getResponse());

                log.info("responseJson = {}", responseJson);

                return JsonUtil.fromJson(responseJson, ScenarioAction.class);
            } catch (Exception e) {
                log.error("error generate response", e);
                tryCount++;
            }
        } while (tryCount < maxRetry);

        return null;
    }

    private String loadPromptTemplate() {
        InputStream stream = getClass().getClassLoader().getResourceAsStream("prompts/scenario-prompt.md");
        assert stream != null;
        try {
            return IOUtils.toString(stream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("failed to load prompt template", e);
            throw new ServiceException("failed to load prompt template");
        }
    }

    private String normalize(String input) {
        if (input == null) return null;
        return input.replaceAll("^```json\\s*", "")
                .replaceAll("^```\\s*", "")
                .replaceAll("```$", "")
                .replaceAll("(?s)<think>.*?</think>", "")
                .replaceAll("^\"\\s*", "")
                .trim();
    }

}
