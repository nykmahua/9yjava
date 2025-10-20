package com.vire.code.scenario.scenario.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.vo.NetworkComm;
import com.vire.code.scenario.scenario.entity.vo.NetworkTypology;
import com.vire.code.scenario.scenario.entity.vo.WSNetworkMessage;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@ExtensionMethod(WsUtil.class)
@ServerEndpoint("/ws/network-replay")
@Component
public class NetworkReplayWs {

    @OnOpen
    public void onOpen(Session session) throws IOException {
        List<WSNetworkMessage<?>> messages = getMessages(session);
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        new Thread(() -> {
            try {
                long baseTime = 0;
                for (WSNetworkMessage<?> message : messages) {
                    long time = message.getTime();
                    long delay = time - baseTime;
                    Thread.sleep(delay);
                    if (session.isOpen()) {
                        message.setTime(time);
                        String str = mapper.writeValueAsString(message);
                        session.sendMessage(str);
                    }
                    baseTime = time;
                }
                if (session.isOpen()) {
                    session.close();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    @OnMessage
    public void onMessage(Session session, String message) {
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("一个数据回放 websocket 连接出现错误，session: {}", session, throwable);
        try {
            session.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<WSNetworkMessage<?>> getMessages(Session session) throws IOException {
        Long recordId = session.getLongQueryParam("recordId", true);
        Long round = session.getLongQueryParam("round", true);

        IReplayRecordService replayRecordService = ApplicationContext.getBean(IReplayRecordService.class);

        List<WSNetworkMessage<?>> messages = new ArrayList<>();

        List<NetworkTypology> typologies = replayRecordService.getNetworkTypologyData(recordId, round);
        if (typologies != null) {
            for (NetworkTypology typology : typologies) {
                long time = toMillis(typology.getTime());
                WSNetworkMessage<NetworkTypology> message = new WSNetworkMessage<>("network-typology", time, typology);
                messages.add(message);
            }
        }

        List<NetworkComm> comms = replayRecordService.getNetworkCommunicateData(recordId, round);
        if (comms != null) {
            for (NetworkComm comm : comms) {
                long time = toMillis(comm.getTime());
                WSNetworkMessage<NetworkComm> message = new WSNetworkMessage<>("network-comm", time, comm);
                messages.add(message);
            }
        }

        Collections.sort(messages);

        return messages;
    }

    private long toMillis(String time) {
        if (time == null) {
            return 0;
        }
        return (long) (Double.parseDouble(time) * 1000);
    }

}
