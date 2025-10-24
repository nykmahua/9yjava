package com.vire.code.scenario.scenario.utils.networkreplay;

import com.vire.code.scenario.scenario.utils.WsUtil;

import javax.websocket.Session;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WsSessionManager {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public synchronized void addSession(String id, Session session) {
        sessions.put(id, session);
    }

    public synchronized void removeSession(String id) throws IOException {
        Session session = sessions.get(id);
        if (session != null && session.isOpen()) {
            session.close();
            sessions.remove(id);
        }
    }

    public synchronized void sendMessage(String id, Object message) {
        Session session = sessions.get(id);
        if (session != null) {
            if (session.isOpen()) {
                WsUtil.sendMessage(session, message);
            }
        }
    }

}
