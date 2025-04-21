package com.vire.code.base.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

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
    public static <T> List<T> readListValue(String json, T t) {
        return MAPPER.readValue(json, new TypeReference<List<T>>() {
        });
    }

    @SneakyThrows
    public static <T> T[] readArrayValue(String json, Class<T> clazz) {
        return MAPPER.readValue(json, MAPPER.getTypeFactory().constructArrayType(clazz));
    }

    @SneakyThrows
    public static String toJsonStr(Object o) {
        return MAPPER.writeValueAsString(o);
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


}
