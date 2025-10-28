package com.vire.code.scenario.scenario.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.websocket.Session;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/3 9:12
 */
@Slf4j
public class WsUtil {

    private static ObjectMapper MAPPER = JsonObjectUtil.getObjectMapper();

    public static void sendMessageAsync(Session session, String msg) {
        session.getAsyncRemote().sendText(msg);
    }

    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    public static void sendMessage(Session session, String msg) {
        try {
            if (session == null) {
                return;
            }
            synchronized (session) {
                session.getBasicRemote().sendText(msg);
            }
        } catch (IOException e) {
            log.error("消息发送失败", e);
        }
    }

    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    public static void sendMessage(Session session, Object obj) {
        try {
            if (session == null) {
                return;
            }
            synchronized (session) {
                session.getBasicRemote().sendText(MAPPER.writeValueAsString(obj));
            }
        } catch (IOException e) {
            log.error("消息发送失败", e);
        }
    }

    public static Long getLongQueryParam(Session session, String paramName, boolean required) {
        String param = getStringQueryParam(session, paramName, required);
        if (StringUtils.isEmpty(param) && !required) {
            return null;
        }
        try {
            return Long.parseLong(param);
        } catch (NumberFormatException e) {
            sendMessage(session, paramName + "(" + param + ")不能转为Long类型");
            throw e;
        }
    }

    public static Integer getIntegerQueryParam(Session session, String paramName, boolean required) {
        String param = getStringQueryParam(session, paramName, required);
        if (StringUtils.isEmpty(param) && !required) {
            return null;
        }
        try {
            return Integer.parseInt(param);
        } catch (NumberFormatException e) {
            sendMessage(session, paramName + "(" + param + ")不能转为Integer类型");
            throw e;
        }
    }

    public static Double getDoubleQueryParam(Session session, String paramName, boolean required) {
        String param = getStringQueryParam(session, paramName, required);
        if (StringUtils.isEmpty(param) && !required) {
            return null;
        }
        try {
            return Double.parseDouble(param);
        } catch (NumberFormatException e) {
            sendMessage(session, paramName + "(" + param + ")不能转为Double类型");
            throw e;
        }
    }

    public static Boolean getBoolQueryParam(Session session, String paramName, boolean required) {
        String param = getStringQueryParam(session, paramName, required);
        if (StringUtils.isEmpty(param) && !required) {
            return null;
        }
        try {
            return Boolean.parseBoolean(param);
        } catch (NumberFormatException e) {
            sendMessage(session, paramName + "(" + param + ")不能转为Boolean类型");
            throw e;
        }
    }

    public static String getStringQueryParam(Session session, String paramName, boolean required) {
        Map<String, List<String>> parameterMap = session.getRequestParameterMap();
        List<String> paramList = parameterMap.getOrDefault(paramName, Collections.emptyList());
        if (paramList.isEmpty() && required) {
            sendMessage(session, paramName + "不能为空");
            try {
                session.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        if (paramList.isEmpty() && !required) {
            return "";
        }
        return paramList.get(0);
    }

}
