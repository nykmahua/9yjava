package com.vire.code.scenario.scenario.ot;

import javax.websocket.Session;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/14 13:48
 */
public class ServerManager {

    private static final Map<String, SingleDocumentServer> documentServerMap = new HashMap<>();

    public static void addClient(Session session, String docId, String userId) {
        synchronized (docId.intern()) {
            SingleDocumentServer singleDocumentServer = documentServerMap.get(docId);
            if (Objects.isNull(singleDocumentServer)) {
                singleDocumentServer = new SingleDocumentServer();
                // TODO docId指定的文档

                documentServerMap.put(docId, singleDocumentServer);
            }
            singleDocumentServer.addClient(session, userId);
        }
    }

    public static void receiveClientMessage(String sessionId, String docId, ClientRequestMessage message) {
        SingleDocumentServer singleDocumentServer = documentServerMap.get(docId);
        if (Objects.nonNull(singleDocumentServer)) {
            TextOperation operation = singleDocumentServer.receiveOperation(message.getRevision(), message.getOperation());
            ClientResponseMessage clientResponseMessage = new ClientResponseMessage();
            clientResponseMessage.setOperation(operation);
            clientResponseMessage.setUserId(message.getUserId());
            broadcast(docId, clientResponseMessage);
        } else {
            // 不存在则向指定session发送错误消息
            // TODO
        }
    }

    private static void broadcast(String docId, ClientResponseMessage message) {
        SingleDocumentServer singleDocumentServer = documentServerMap.get(docId);
        singleDocumentServer.broadcast(message);
    }
}
