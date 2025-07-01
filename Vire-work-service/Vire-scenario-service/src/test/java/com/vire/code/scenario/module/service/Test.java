package com.vire.code.scenario.module.service;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class Test {
    public static void main(String[] args) {
        String url = "http://192.168.20.5:60030/api/scenario-service/coverage/calculate/propMatch/calculateAll";
        String bodyTpl = "{\n" +
                "  \"input\": {\n" +
                "    \"frequency\": %d\n" +
                "  }\n" +
                "}";

        String lastProp = "";
        int freqMin = 1;
        int freqLastFreq = 0;
        int skip = 10_000;
        Map<Integer, String> t = new HashMap<>();
        for (int i = 0; i < 99999_9999; i ++) {
        }

        for (int i = 0; i < 99999_9999; i += skip) {
            if (i == 0) {
                continue;
            }

            String body = String.format(bodyTpl, i);
            String response = HttpUtil.post(url, body);
            JSONObject object = JSON.parseObject(response);
            JSONObject data = object.getJSONObject("data");
            JSONArray result = data.getJSONArray("result");
            String propName = result.stream().map(v -> ((JSONObject) v).getString("propName")).collect(Collectors.joining(",")).toString();

            if (!propName.equals(lastProp)) {
                if ("".equals(lastProp)) {
                    lastProp = propName;
                    freqLastFreq = i;
                    continue;
                }
                System.out.printf("freqMin: %d, freqMax: %d, name: %s%n", freqMin, freqLastFreq + (skip - 1), lastProp);
                freqMin = i;
            }

            lastProp = propName;
            freqLastFreq = i;
        }
    }
}
