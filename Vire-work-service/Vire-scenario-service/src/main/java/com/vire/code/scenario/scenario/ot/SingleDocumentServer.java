package com.vire.code.scenario.scenario.ot;

import com.vire.code.scenario.module.utils.JsonObjectUtil;

import javax.websocket.Session;
import java.util.*;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/14 11:26
 */
public class SingleDocumentServer {

    /**
     * 文档的ID
     */
    private String document;
    private final List<TextOperation> operations = new ArrayList<>();

    // sessionId -> clientInfo
    private Map<String, ClientInfo> clients = new HashMap<>();

    /**
     * 服务器收到客户端的操作后，基于当前的操作记录栈，生成一个新的操作
     *
     * @param revision
     * @param operation
     * @return
     */
    public TextOperation receiveOperation(int revision, TextOperation operation) {
        if (revision < 0 || this.operations.size() < revision) {
            throw new Error("operation revision not in history");
        }
        List<TextOperation> concurrentOperations;
        if (this.operations.size() == revision) {
            concurrentOperations = new ArrayList<>();
        } else {
            concurrentOperations = this.operations.subList(revision, this.operations.size());
        }
        for (TextOperation operation1 : concurrentOperations) {
            operation = TextOperation.transform(operation, operation1)[0];
        }

        this.document = operation.apply(this.document);
        this.operations.add(operation);

        return operation;
    }

    /**
     * 广播消息
     *
     * @param responseMessage
     */
    public void broadcast(ClientResponseMessage responseMessage) {
        for (ClientInfo clientInfo : clients.values()) {
            clientInfo.getSession().getAsyncRemote().sendText(JsonObjectUtil.toJsonString(responseMessage));
        }
    }

    public void addClient(Session session, String userId) {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setSession(session);
        clientInfo.setUserId(userId);
        clients.put(session.getId(), clientInfo);
    }
}
