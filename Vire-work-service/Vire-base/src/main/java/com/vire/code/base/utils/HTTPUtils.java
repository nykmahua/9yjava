package com.vire.code.base.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.config.HTTPProperties;
import com.vire.code.base.entity.vo.hg.HGPoiVO;
import com.vire.code.exception.ServiceException;
import org.apache.commons.io.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * HTTP 请求调用工具类
 */
public class HTTPUtils {

    private final HTTPProperties httpProperties;

    public HTTPUtils(HTTPProperties httpProperties) {
        this.httpProperties = httpProperties;
    }

    public List<HGPoiVO> invokeHTTPHGPoi(String location) {
        Map<String, Object> params = new HashMap<>();
        params.put("page_num", 1);
        params.put("page_size", 10);
        params.put("query", location);
        try (HttpResponse response = HttpRequest.get(httpProperties.getHg_poi_address())
                .form(params)
                .execute()) {
            String body = response.body();
            return convertArrayHGHTTPResponse(body, HGPoiVO.class);
        }
    }

    public HGPoiVO invokeHGPoiAndGetPoiVO(String location) {
        List<HGPoiVO> hgPoiVOS = invokeHTTPHGPoi(location);
        if (CollUtils.isEmpty(hgPoiVOS)) {
            return null;
        }
        return hgPoiVOS.get(0);
    }

    /**
     * 转换恒歌 HTTP 请求并把结果封装为对象
     *
     * @param body  请求结果
     * @param clazz 对象
     * @param <T>   泛型
     * @return 类对象
     */
    private static <T> List<T> convertArrayHGHTTPResponse(String body, Class<T> clazz) {
        JSONObject jsonObject = JSONObject.parseObject(body);
        String statusCode = jsonObject.get("statusCode").toString();
        if (statusCode.equals("200")) {
            String items = jsonObject.get("items").toString();
            return JSONArray.parseArray(items, clazz);
        }
        throw new ServiceException("调用恒歌服务失败");
    }

    public boolean test = true;

    public String invokeHTTPDIFY(String query, Long userId) {
        if (test) {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            try (InputStream stream = getClass().getClassLoader().getResourceAsStream("prompts/result.json")) {
                JsonNode node = objectMapper.readTree(stream);
                return node.get("answer").asText();
            } catch (IOException e) {
                throw new ServiceException("failed to load prompt template");
            }
        }

        // 接口地址
        String url = httpProperties.getHost_dify() + "/v1/chat-messages";

        // 1. 构造请求参数
        JSONObject body = new JSONObject();
        body.put("query", query);
        body.put("response_mode", "blocking"); // 同步执行
        body.put("user", userId.toString());

        body.put("inputs", new JSONObject());

        try (HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + httpProperties.getApi_key_dify())
                .header("Content-Type", "application/json")
                .body(body.toString())
                .timeout(6000000)  // 超时设长一点，避免工作流没跑完就断
                .execute()) {

            String bodyStr = response.body();
            JSONObject jsonObject = JSONObject.parseObject(bodyStr);
            return jsonObject.getString("answer");
            // 直接拿到完整 answer
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Dify ChatFlow 流式调用 + 自动合并最终结果
     * 适配 所有 Hutool 版本（无executeAsync参数问题）
     */
    public String invokeDifyChatFlowFinal(String query, Long userId) {
        String url = httpProperties.getHost_dify() + "/v1/chat-messages";

        // 1. 构建请求参数（Fastjson2）
        JSONObject body = new JSONObject();
        body.put("query", query);
        body.put("response_mode", "streaming"); // 流式，不卡死
        body.put("user", String.valueOf(userId));
        body.put("inputs", new JSONObject());

        StringBuilder fullAnswer = new StringBuilder();

        try (HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + httpProperties.getApi_key_dify())
                .header("Content-Type", "application/json")
                .body(body.toJSONString())
                .timeout(120000)
                .execute()) {

            // 2. 读取流式数据流（最稳、最兼容、老Hutool必用）
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.bodyStream(), StandardCharsets.UTF_8)
            );

            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("data: ")) continue;

                String data = line.substring(6).trim();
                if ("[DONE]".equals(data)) break;

                try {
                    JSONObject jsonObject = JSON.parseObject(data);
                    String answer = jsonObject.getString("answer");
                    if (answer != null) {
                        fullAnswer.append(answer);
                    }
                } catch (Exception ignored) {
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "调用出错：" + e.getMessage();
        }

        // 3. 返回【完整合并后的最终结果】
        return fullAnswer.toString();
    }
}
