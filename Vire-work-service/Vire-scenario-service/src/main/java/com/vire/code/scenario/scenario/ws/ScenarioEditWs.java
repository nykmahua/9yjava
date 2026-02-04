package com.vire.code.scenario.scenario.ws;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.vire.code.base.config.GlobalConst;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.Data;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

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
    private static InnerUserFeign innerUserFeign;

    private static final Map<String, List<Session>> clients = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        log.info("-----------------------想定编辑WS初始化---------------------");
        scenarioService = SpringUtil.getBean(IScenarioService.class);
        innerUserFeign = SpringUtil.getBean(InnerUserFeign.class);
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
                    log.info("ping消息发送失败,sessionId:{}, message:{}", session.getId(), e.getMessage());
                }
            }
        }
    }

    //----------------------连接内变量--------------------------

    @OnOpen
    public void onOpen(Session session) {
        String scenarioEditId = session.getStringQueryParam(GlobalConst.SCENARIO_EDIT_ID, true);
        long scenarioId = session.getLongQueryParam("scenarioId", true);
        //验证想定编辑ID是否正确
        try {
            ScenarioCacheUtil.getNativeId(scenarioEditId);
        } catch (Exception e) {
            try {
                log.error("想定编辑ID异常, scenarioEditId,{}: {}", scenarioEditId, e.getMessage());
                session.close();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            return;
        }

        String randomPageId = session.getStringQueryParam(GlobalConst.RANDOM_PAGE_ID, false);
//        if (StringUtils.isBlank(randomPageId)) {
//            log.error("想定编辑未获取到" + GlobalConst.RANDOM_PAGE_ID);
//            throw new ServiceException("想定编辑未获取到" + GlobalConst.RANDOM_PAGE_ID);
//        }
        addClient(scenarioEditId, session);
        broadcastUserUpdate(session);
        log.info("想定编辑WS连接已建立, sessionId:{}, scenarioEditId:{}, scenarioId:{}, randomPageId:{}", session.getId(), scenarioEditId, scenarioId, randomPageId);
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        log.info("想定编辑WS连接已关闭, sessionId: {}, reason:{}", session.getId(), closeReason);
        String scenarioEditId = session.getStringQueryParam(GlobalConst.SCENARIO_EDIT_ID, true);
        synchronized (clients) {
            // 连接关闭时，关闭对应的用户ID
            removeClient(scenarioEditId, session);
            Long userId = session.getLongQueryParam("userId", true);
            scenarioService.close(scenarioEditId, userId);

            broadcastUserUpdate(session);

            try {
                if (!hasActiveClient(scenarioEditId)) {
                    //所有客户端都已经关闭，移除想定缓存
                    log.info("所有客户端都已关闭, scenarioEditId:{},", scenarioEditId);
                    scenarioService.close(scenarioEditId);
                }
            } catch (Exception ignore) {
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
            if (sessions.isEmpty()) {
                clients.remove(scenarioEditId);
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("想定编辑WS连接出现错误, session:{}", session, throwable);
        try {
            session.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        // empty
    }

    /**
     * 是否存在活跃的客户端
     *
     * @param scenarioEditId
     * @return
     */
    public static boolean hasActiveClient(String scenarioEditId) {
        synchronized (clients) {
            return CollectionUtil.isNotEmpty(clients.get(scenarioEditId));
        }
    }

    public static void broadcastEvent(Event event) {
        String scenarioEditId = ScenarioCacheUtil.getScenarioEditId();
        if (StringUtils.isBlank(scenarioEditId)) {
            return;
        }
        String message = JsonObjectUtil.toJsonString(event);
        List<Session> sessions = clients.get(scenarioEditId);
        if (CollectionUtil.isEmpty(sessions)) {
            return;
        }
        for (Session session : sessions) {
            try {
                // 向非当前页面发送的变更进行推送
                String pageId = session.getStringQueryParam(GlobalConst.RANDOM_PAGE_ID, false);
                if (StringUtils.isNotBlank(pageId) && !pageId.equals(ScenarioCacheUtil.getPageId())) {
                    session.getAsyncRemote().sendText(message);
                }
            } catch (Exception e) {
                log.error("向客户端发送消息时发生错误, {}", session.getId(), e);
            }
        }
    }

    private static void broadcastUserUpdate(Session currentSession) {
        try {
            String scenarioEditId = currentSession.getStringQueryParam(GlobalConst.SCENARIO_EDIT_ID, true);
            if (StringUtils.isBlank(scenarioEditId)) {
                return;
            }
            List<Session> sessions = clients.get(scenarioEditId);
            if (CollectionUtil.isEmpty(sessions)) {
                return;
            }
            Set<Long> userIds = sessions.stream().map(a -> a.getLongQueryParam("userId", true)).collect(Collectors.toSet());
            if (CollectionUtil.isEmpty(userIds)) {
                return;
            }
            Map<Long, String> userInfos = ResultHandleUtil.handle(() -> innerUserFeign.userNameMap(new ArrayList<>(userIds)), "获取用户信息失败");
            for (Session session : sessions) {
                try {
                    session.getAsyncRemote().sendText(JsonObjectUtil.toJsonString(Event.of(EventType.USER_UPDATE, JsonObjectUtil.toJsonString(userInfos))));
                } catch (Exception ignore) {
                    log.error("向客户端发送消息时发生错误, {}", session.getId(), ignore);
                }
            }
        } catch (Exception e) {
            log.error("向客户端发送消息时发生错误, {}", currentSession.getId(), e);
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

    }

    public enum EventType {
        PLATFORM_NEW,
        PLATFORM_DELETE,

        PLATFORM_OR_TYPE_COMPONENT_ADD,
        PLATFORM_OR_TYPE_COMPONENT_DELETE,
        PLATFORM_OR_TYPE_COMPONENT_EDIT,

        FILE_UPDATE, // 文件内容更新
        FILE_CHANGE, // 文件新增/删除/重命名

        // 模型库关联事件
        MODEL_LIBRARY_LINK,
        START_UP_CHANGED,

        USER_UPDATE, // 用户更新
    }
}
