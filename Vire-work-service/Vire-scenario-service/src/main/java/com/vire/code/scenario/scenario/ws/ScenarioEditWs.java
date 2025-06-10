package com.vire.code.scenario.scenario.ws;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.Data;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 想定编辑WebSocket（包含协同编辑、想定心跳）
 *
 * @author limeijin@vire.cn
 * @since 2024/12/2 17:57
 */
@Slf4j
@ExtensionMethod(WsUtil.class)
@ServerEndpoint("/ws/scenarioEdit/")
@Component
public class ScenarioEditWs {

    private static IScenarioService scenarioService;

    private static final Map<String, List<Session>> clients = new ConcurrentHashMap<>();
//    private static final ExecutorService executors = Executors.newFixedThreadPool(20);

    @PostConstruct
    public void init() {
        log.info("-----------------------ScenarioEditWs初始化---------------------");
        scenarioService = SpringUtil.getBean(IScenarioService.class);
    }

    //30s给所有连接发送心跳，并自动维持想定心跳
    @Scheduled(fixedRate = 30 * 1000)
    public void sendPing() {
        for (Map.Entry<String, List<Session>> entry : clients.entrySet()) {
            //维持心跳
            try {
                scenarioService.heartBeat(entry.getKey());
            } catch (Exception ignored) {
            }
            for (Session session : entry.getValue()) {
                try {
                    session.getBasicRemote().sendPing(ByteBuffer.wrap("ping".getBytes()));
                } catch (IOException e) {
                    log.info("ping消息发送失败,sessionID:{}：{}", session.getId(), e.getMessage());
                }
            }
        }
    }


    //----------------------连接内变量--------------------------

    @OnOpen
    public void onOpen(Session session) {
        String scenarioEditId = session.getStringQueryParam("scenarioEditId", true);
        long scenarioId = session.getLongQueryParam("scenarioId", true);
        log.info("建立一个想定编辑websocket连接,sessionId:{}, scenarioEditId:{}, scenarioId:{}", session.getId(), scenarioEditId, scenarioId);
        //验证编辑id是否正确
        try {
            ScenarioCacheUtil.getNativeId(scenarioEditId);
        } catch (Exception e) {
            try {
                log.info("想定编辑ID异常,scenarioEditId,{}: {}", scenarioEditId, e.getMessage());
                session.close();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            return;
        }
        addClient(scenarioEditId, session);
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        log.info("一个想定编辑websocket连接已关闭，sessionId: {}, reason:{}", session.getId(), closeReason);
        String scenarioEditId = session.getStringQueryParam("scenarioEditId", true);
        synchronized (clients) {
            removeClient(scenarioEditId, session);
            List<Session> sessions = clients.get(scenarioEditId);
            if (CollectionUtil.isEmpty(sessions)) {
                //所有客户端都已经关闭，移除想定缓存
                log.info("所有客户端都已关闭,scenarioEditId: {},", scenarioEditId);
                scenarioService.close(scenarioEditId);
            }
        }

    }

    private void addClient(String scenarioEditId, Session session) {
        synchronized (clients) {
            List<Session> sessions = clients.get(scenarioEditId);
            if (Objects.isNull(sessions)) {
                sessions = new ArrayList<>();
                clients.put(scenarioEditId, sessions);
            }
            sessions.add(session);
        }
    }

    private void removeClient(String scenarioEditId, Session session) {
        synchronized (clients) {
            List<Session> sessions = clients.get(scenarioEditId);
            sessions.remove(session);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("一个想定编辑websocket连接出现错误，session: {}", session, throwable);
        try {
            session.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @OnMessage
    public void onMessage(Session session, String message) {

    }

    public static boolean hasActiveClient(String scenarioEditId) {
        synchronized (clients) {
            return CollectionUtil.isNotEmpty(clients.get(scenarioEditId));
        }
    }

    public static void broadcastEvent(String scenarioEditId, Long exceptUserId, Event event) {
        String message = JsonObjectUtil.toJsonString(event);
        List<Session> sessions = clients.get(scenarioEditId);
        if (CollectionUtil.isEmpty(sessions)) {
            return;
        }
        for (Session session : sessions) {
            try {
                if (!session.getLongQueryParam("userId", true).equals(exceptUserId)) {
                    session.getAsyncRemote().sendText(message);
                }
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
