package com.vire.code.scenario.scenario.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.vo.NetworkComm;
import com.vire.code.scenario.scenario.entity.vo.NetworkTypology;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.List;

@Slf4j
@ExtensionMethod(WsUtil.class)
@ServerEndpoint("/ws/network-replay")
@Component
public class NetworkReplayWs {

    @OnOpen
    public void onOpen(Session session) throws IOException {
        Long recordId = session.getLongQueryParam("recordId", true);
        Long round = session.getLongQueryParam("round", true);
        String type = session.getStringQueryParam("type", true);

        IReplayRecordService replayRecordService = ApplicationContext.getBean(IReplayRecordService.class);
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        switch (type) {
            case "network-typology":
                new Thread(() -> {
                    try {
                        List<NetworkTypology> typologies = replayRecordService.getNetworkTypologyData(recordId, round);
                        long baseTime = 0;
                        for (NetworkTypology typology : typologies) {
                            long time = parseTime(typology.getTime());
                            long delay = time - baseTime;
                            Thread.sleep(delay);

                            String str = mapper.writeValueAsString(typology);
                            if(session.isOpen()){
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
                break;
            case "network-comm":
                new Thread(() -> {
                    try {
                        List<NetworkComm> comms = replayRecordService.getNetworkCommunicateData(recordId, round);
                        long baseTime = 0;
                        for (NetworkComm comm : comms) {
                            long time = parseTime(comm.getTime());
                            long delay = time - baseTime;
                            Thread.sleep(delay);

                            String str = mapper.writeValueAsString(comm);
                            if(session.isOpen()){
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

    private long parseTime(String time) {
        if (time == null) {
            return 0;
        }
        return (long) (Double.parseDouble(time) * 1000);
    }

}
