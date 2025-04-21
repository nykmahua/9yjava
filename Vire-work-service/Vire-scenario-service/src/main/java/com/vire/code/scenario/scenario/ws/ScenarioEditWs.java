package com.vire.code.scenario.scenario.ws;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.Data;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 协同编辑WebSocket
 * @author limeijin@vire.cn
 * @since 2024/12/2 17:57
 */
@Slf4j
@ExtensionMethod(WsUtil.class)
//@ServerEndpoint("/ws/scenarioEdit/")
//@Component
public class ScenarioEditWs {

    private static final Map<String, List<Session>> clients = new ConcurrentHashMap<>();
//    private static final ExecutorService executors = Executors.newFixedThreadPool(20);

    @PostConstruct
    public void init() {
        log.info("-----------------------ws初始化---------------------");
    }

    //----------------------连接内变量--------------------------

    @OnOpen
    public void onOpen(Session session) {
        String scenarioEditId = session.getStringQueryParam("scenarioEditId", true);
        long scenarioId = session.getLongQueryParam("scenarioId", true);
        log.info("建立一个快速仿真websocket连接,sessionId:{}, scenarioEditId:{}, scenarioId:{}", session.getId(), scenarioEditId, scenarioId);
        synchronized (ScenarioEditWs.class) {
            List<Session> sessions = clients.get(scenarioEditId);
            if (Objects.isNull(sessions)) {
                sessions = new ArrayList<>();
                clients.put(scenarioEditId, sessions);
            }
            sessions.add(session);
        }
        // Websocket协议里自动会支持协议
//        new Thread(() -> {
//            int count = 0;
//            while (true) {
//                try {
//                    Thread.sleep(6000);
//                    HashMap<String, Object> msgMap = new HashMap<>();
//                    msgMap.put("type", "PING");
//                    msgMap.put("msg", "ping");
//                    String message = JacksonUtil.toJsonStr(msgMap);
//                    if (session.isOpen() && count <= 100) {
//                        session.sendMessage(message);
//                    } else {
//                        break;
//                    }
//                    count++;
//                } catch (Exception e) {
//                    log.error("ping线程异常", e);
//                    break;
//                }
//            }
//        }, "quick-simulation-ping-" + session.getId()).start();
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        log.info("一个快速仿真websocket连接已关闭，sessionId: {}, reason:{}", session.getId(), closeReason);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("一个快速仿真websocket连接出现错误，session: {}", session, throwable);
        try {
            session.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @OnMessage
    public void onMessage(Session session, String message) {

    }

    public static void broadcastEvent(String scenarioEditId, Event event) {
        String message = JsonObjectUtil.toJsonString(event);
        List<Session> sessions = clients.get(scenarioEditId);
        if (CollectionUtil.isEmpty(sessions)) {
            return;
        }
        for (Session session : sessions) {
            try {
                session.getAsyncRemote().sendText(message);
            } catch (Exception e) {
                log.error("向客户端发送消息时发生错误, {}", session.getId(), e);
            }
        }
    }

    public static void broadcastEvent(String scenarioEditId, String message) {
        List<Session> sessions = clients.get(scenarioEditId);
        if (CollectionUtil.isEmpty(sessions)) {
            return;
        }
        for (Session session : sessions) {
            try {
                session.getAsyncRemote().sendText(message);
            } catch (Exception e) {
                log.error("向客户端发送消息时发生错误, {}", session.getId(), e);
            }
        }
    }

    @Data
    public static class Event {
        private EventType type;
        private String message = "";

        public static Event of(EventType type, String message) {
            Event event = new Event();
            event.setType(type);
            event.setMessage(message);
            return event;
        }

        public static Event of(EventType type) {
            Event event = new Event();
            event.setType(type);
            return event;
        }

    }

    public enum EventType {
        PLATFORM_NEW,
        PLATFORM_DELETE,

        FILE_UPDATE,
        FILE_CHANGE,

        PLATFORM_OR_TYPE_COMPONENT_ADD,
        PLATFORM_OR_TYPE_COMPONENT_DELETE,
        PLATFORM_OR_TYPE_COMPONENT_EDIT,

    }
}
