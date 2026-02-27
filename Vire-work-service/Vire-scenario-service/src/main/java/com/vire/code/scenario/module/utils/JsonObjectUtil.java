package com.vire.code.scenario.module.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.exception.ServiceException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author luohuanran@vire.cn
 * @date 2025/1/9 15:32
 */
@Slf4j
public class JsonObjectUtil {

    @Getter
    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static JsonNode readTree(String content) {
        try {
            return objectMapper.readTree(content);
        } catch (JsonProcessingException e) {
            log.error("反序列化异常", e);
            throw new ServiceException("反序列化异常");
        }
    }

    public static <T> T readValue(String content, Class<T> tClass) {
        try {
            return objectMapper.readValue(content, tClass);
        } catch (JsonProcessingException e) {
            log.error("反序列化异常", e);
            throw new ServiceException("反序列化异常");
        }
    }

    public static <T> T readValue(Resource resource, Class<T> tClass) {
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, tClass);
        } catch (JsonProcessingException e) {
            log.error("反序列化异常", e);
            throw new ServiceException("反序列化异常");
        } catch (IOException e) {
            log.error("IO异常", e);
            throw new ServiceException("IO异常");
        }
    }

    public static String toJsonString(Object o) {
        try {
            return new ObjectMapper().writeValueAsString(o);
        } catch (JsonProcessingException e) {
            log.error("序列化异常", e);
            throw new ServiceException("序列化异常");
        }
    }
}
