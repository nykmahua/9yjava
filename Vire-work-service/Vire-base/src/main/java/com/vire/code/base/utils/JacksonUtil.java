package com.vire.code.base.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/13 8:34
 */
@Slf4j
public class JacksonUtil {
    public static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.registerModule(new JavaTimeModule());
        MAPPER.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        MAPPER.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    @SneakyThrows
    public static <T> T readValue(String json, Class<T> clazz) {
        return MAPPER.readValue(json, clazz);
    }

    @SneakyThrows
    public static <T> T readValue(String json, TypeReference<T> reference) {
        return MAPPER.readValue(json, reference);
    }


    @SneakyThrows
    public static <T> List<T> readListValue(String json, Class<T> clazz) {
        return MAPPER.readValue(json, MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
    }

    @SneakyThrows
    public static <T> List<T> readListValue(InputStream stream, Class<T> clazz) {
        return MAPPER.readValue(stream, MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
    }

    @SneakyThrows
    public static <T> List<T> readListValue(byte[] data, Class<T> clazz) {
        return MAPPER.readValue(data, MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
    }

    @SneakyThrows
    @SuppressWarnings({"unchecked"})
    public static <K, V> Map<K, V> readMapValue(String json) {
        return readValue(json, Map.class);
    }

    @SneakyThrows
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <K, V> List<Map<K, V>> readMapListValue(String json) {
        return (List) readListValue(json, Map.class);
    }

    @SneakyThrows
    public static String toJsonStr(Object o) {
        return MAPPER.writeValueAsString(o);
    }

    @SuppressWarnings("unchecked")
    public static <V> Map<String, V> beanToMap(Object obj) {
        try {
            return MAPPER.convertValue(obj, Map.class);
        } catch (Exception e) {
            return readMapValue(toJsonStr(obj));
        }
    }

    public static boolean validate(String json) {
        try {
            MAPPER.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            log.info("json验证为无效：" + e.getLocalizedMessage());
            return false;
        }
    }

    /**
     * 入口方法：传入 JSON 字符串，自动清理所有 "null" 字符串 → null
     */
    public static String cleanNullString(String jsonStr) {
        Object jsonObj = JSON.parse(jsonStr);
        cleanNull(jsonObj);
        return JSON.toJSONString(jsonObj);
    }

    /**
     * 递归清理：支持 JSONObject / JSONArray
     */
    private static void cleanNull(Object obj) {
        if (obj instanceof JSONObject) {
            JSONObject json = (JSONObject) obj;

            for (Map.Entry<String, Object> entry : json.entrySet()) {
                Object val = entry.getValue();

                if ("null".equals(val)) {
                    entry.setValue(null); // 字符串"null" → 真正null
                } else if (val instanceof JSONObject || val instanceof JSONArray) {
                    cleanNull(val);
                }
            }
        }
        // 处理数组
        else if (obj instanceof JSONArray) {
            JSONArray array = (JSONArray) obj;
            for (int i = 0; i < array.size(); i++) {
                Object val = array.get(i);
                if ("null".equals(val)) {
                    array.set(i, null);
                } else if (val instanceof JSONObject || val instanceof JSONArray) {
                    cleanNull(val);
                }
            }
        }
    }


    public static <T> List<T> jsonNodeArrayToList(JsonNode arrayNode,Class<T> clazz) {
        return MAPPER.convertValue(
                arrayNode,
                MAPPER.getTypeFactory().constructCollectionType(List.class, clazz)
        );
    }
}
