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

import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.vire.code.scenario.core.agent.clients.ollama.JsonUtil.fromJson;
import static com.vire.code.scenario.core.agent.clients.ollama.JsonUtil.toJson;


@Slf4j
public class OllamaClient {

    private final OkHttpClient httpClient;

    private final String endpoint;

    private final String model;

    public OllamaClient(String endpoint, String model) {
        this.endpoint = endpoint;
        this.model = model;
        this.httpClient = new OkHttpClient()
                .newBuilder()
                .readTimeout(10, TimeUnit.MINUTES)
                .callTimeout(10, TimeUnit.MINUTES)
                .build();
    }

    public OllamaGenerateResponse generate(String prompt) {
        OllamaGenerateRequest request = new OllamaGenerateRequest();
        request.setTemperature(0);
        request.setModel(model);
        request.setPrompt(prompt);

        Request req = new Request.Builder()
                .url(endpoint + "/api/generate")
                .post(RequestBody.create(MediaType.parse("application/json"), toJson(request)))
                .build();

        try (Response response = httpClient.newCall(req).execute()) {
            assert response.body() != null;
            return fromJson(response.body().string(), OllamaGenerateResponse.class);
        } catch (IOException e) {
            log.error("IO Error", e);
            throw new ServiceException("操作生成失败:" + e.getMessage());
        }
    }

}
