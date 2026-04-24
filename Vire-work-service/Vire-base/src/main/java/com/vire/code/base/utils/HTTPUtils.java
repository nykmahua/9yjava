package com.vire.code.base.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.config.HTTPProperties;
import com.vire.code.base.entity.vo.ScenarioMessageVO;
import com.vire.code.base.entity.vo.hg.HGPoiVO;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

/**
 * HTTP 请求调用工具类
 */
@Slf4j
public class HTTPUtils {

    private final HTTPProperties httpProperties;

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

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

    public enum DifyMode {
        NORMAL,
        RECORD,
        REPLAY
    }

    /**
     * 主入口
     */
    public String invokeDifyChatFlowFinal(
            String query,
            Long userId,
            BiConsumer<String, String> onUpdate,
            BiFunction<String, JsonNode, ScenarioMessageVO> function,
            String requestId,
            DifyMode mode) {

        Map<String, Long> nodeStartTimeMap = new HashMap<>();

        if (mode == DifyMode.REPLAY) {
            return replay(requestId, onUpdate, function, nodeStartTimeMap);
        }

        String url = httpProperties.getHost_dify() + "/v1/chat-messages";

        OkHttpClient client = new OkHttpClient.Builder()
                .callTimeout(30, TimeUnit.MINUTES)
                .readTimeout(30, TimeUnit.MINUTES)
                .writeTimeout(30, TimeUnit.MINUTES)
                .build();

        JSONObject body = new JSONObject();
        body.put("query", query);
        body.put("response_mode", "streaming");
        body.put("user", String.valueOf(userId));
        body.put("inputs", new JSONObject());

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + httpProperties.getApi_key_dify())
                .post(RequestBody.create(MediaType.parse("application/json"), body.toJSONString()))
                .build();

        Call call = client.newCall(request);
        StringBuilder fullAnswer = new StringBuilder();

        List<String> recordList = mode == DifyMode.RECORD ? new ArrayList<>() : null;

        try (Response response = call.execute();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(response.body().byteStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {

                if (line.isEmpty() || !line.startsWith("data:")) {
                    continue;
                }

                String data = line.substring(5).trim();

                if (mode == DifyMode.RECORD) {
                    recordList.add(data);
                }

                processLine(data, onUpdate, function, requestId, fullAnswer, nodeStartTimeMap);
            }

        } catch (Exception e) {
            log.info("Dify调用异常/客户端断开", e);
            call.cancel();
            return fullAnswer.toString();
        }

        if (mode == DifyMode.RECORD) {
            writeRecord(requestId, recordList);
        }

        return fullAnswer.toString();
    }

    private void processLine(
            String data,
            BiConsumer<String, String> onUpdate,
            BiFunction<String, JsonNode, ScenarioMessageVO> function,
            String requestId,
            StringBuilder fullAnswer,
            Map<String, Long> nodeStartTimeMap
    ) {

        System.out.println("RAW >>> " + data);

        if ("[DONE]".equals(data)) {
            onUpdate.accept("done", "[DONE]");
            return;
        }

        try {
            JsonNode node = mapper.readTree(data);
            String event = node.path("event").asText();

            JsonNode dataNode = node.path("data");
            String nodeId = dataNode.path("node_id").asText();
            String nodeName = dataNode.path("title").asText("");

            ObjectNode obj = mapper.createObjectNode();

            switch (event) {

                case "message":
                    if (node.hasNonNull("answer")) {
                        String chunk = node.path("answer").asText();
                        fullAnswer.append(chunk);
//                        onUpdate.accept("message", chunk);
                    }
                    break;

                case "node_started":
                    nodeStartTimeMap.put(nodeId, System.currentTimeMillis());

                    obj.put("event", "node_started");
                    obj.put("name", nodeName);
                    obj.put("nodeId", nodeId);

                    onUpdate.accept("node_started", obj.toString());
                    break;

                case "node_finished":
                    Long startTime = nodeStartTimeMap.get(nodeId);
                    long cost = 0;

                    if (startTime != null) {
                        cost = System.currentTimeMillis() - startTime;
                        nodeStartTimeMap.remove(nodeId);
                    }

                    handlerScenarioData(node, function, requestId, onUpdate);

                    obj.put("event", "node_finished");
                    obj.put("name", nodeName);
                    obj.put("nodeId", nodeId);
                    obj.put("cost", cost);

                    onUpdate.accept("node_finished", obj.toString());

                    log.info("节点执行完成: name={}, nodeId={}, cost={}ms", nodeName, nodeId, cost);

                    break;
            }

        } catch (Exception e) {
            log.error("解析 Dify 流数据失败, data={}", data, e);
        }
    }

    /**
     * 回放模式
     */
    private String replay(
            String requestId,
            BiConsumer<String, String> onUpdate,
            BiFunction<String, JsonNode, ScenarioMessageVO> function, Map<String, Long> nodeStartTimeMap) {

        List<String> records = readRecord(requestId);
        StringBuilder fullAnswer = new StringBuilder();

        for (String data : records) {

            processLine(data, onUpdate, function, requestId, fullAnswer, nodeStartTimeMap);

            try {
                Thread.sleep(1); // 模拟流
            } catch (InterruptedException ignored) {
            }
        }

        return fullAnswer.toString();
    }

    /**
     * 写文件
     */
    private void writeRecord(String requestId, List<String> list) {
        try {
            Path path = Paths.get("dify-" + requestId + ".log");
            Files.write(path, list, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("写文件失败", e);
        }
    }

    /**
     * 读文件
     */
    private List<String> readRecord(String requestId) {
        try {
            Path path = Paths.get("dify-" + requestId + ".log");
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("读取回放文件失败", e);
        }
    }

    private void handlerScenarioData(JsonNode node, BiFunction<String, JsonNode, ScenarioMessageVO> function, String requestId, BiConsumer<String, String> onUpdate) {
        if (!node.has("data") || !node.path("data").has("outputs")) {
            return;
        }
        JsonNode inputs = node.get("data").get("outputs");

        Iterator<Map.Entry<String, JsonNode>> fields = inputs.fields();

        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();

            JsonNode valueNode = entry.getValue();

            if (valueNode.isTextual()) {
                String text = valueNode.asText();

                if (text.startsWith("{") && text.endsWith("}")) {
                    try {
                        ObjectMapper mapper = new ObjectMapper();
                        JsonNode innerJson = mapper.readTree(text);
                        ScenarioMessageVO result = function.apply(requestId, innerJson);
                        onUpdate.accept(result.getMessage(), JSONObject.toJSONString(result));
                    } catch (Exception e) {
                        // 不是合法 JSON，忽略
                    }
                }
            }
        }
    }


    public String invokeDifyChatFlow0(String query, Long userId) {
        // 接口地址
        String url = httpProperties.getHost_dify() + "/v1/chat-messages";

        // 1. 构造请求参数
        JSONObject body = new JSONObject();
        body.put("query", query);
        body.put("response_mode", "stream"); // 同步执行
        body.put("user", userId.toString());

        body.put("inputs", new JSONObject());

        try (HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + httpProperties.getApi_key_dify())
                .header("Content-Type", "application/json")
                .body(body.toString())
                .timeout(6000000)  // 超时设长一点，避免工作流没跑完就断
                .executeAsync()) {

            BufferedReader reader = new BufferedReader(new InputStreamReader(response.bodyStream()));

            String line;
            while ((line = reader.readLine()) != null) {

                if (line.startsWith("data: ")) {
                    String json = line.substring(6);

                    // 如果结束
                    if ("[DONE]".equals(json)) {
                        System.out.println("=== 全部节点执行完毕 ===");
                        break;
                    }

                    // ==========================================
                    // ✅ ✅ ✅ 这里就是：每个节点返回的数据！！！
                    // ==========================================
                    System.out.println("收到节点返回：" + json);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
