package com.vire.code.scenario.scenario.ws;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.vo.WSNetworkMessage;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.WsUtil;
import com.vire.code.scenario.scenario.utils.networkreplay.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@ServerEndpoint("/ws/network-replay")
@Component
public class NetworkReplayWs {

    private final WsSessionManager sessionManager;

    private final NetworkReplayManager networkReplayManager;

    private final ObjectMapper objectMapper = JsonObjectUtil.getObjectMapper();

    public NetworkReplayWs() {
        this.sessionManager = new WsSessionManager();
        this.networkReplayManager = new NetworkReplayManager();
    }

    @OnOpen
    public void onOpen(Session session) throws IOException {
        initReplayTask(session);
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        String id = WsUtil.getStringQueryParam(session, "taskId", true);

        NetworkReplayCommand cmd;
        try {
            cmd = objectMapper.readValue(message, NetworkReplayCommand.class);
        } catch (JsonProcessingException e) {
            WSNetworkMessage<String> errMsg = new WSNetworkMessage<>("error-msg", 0, "无效的控制指令");
            WsUtil.sendMessage(session, errMsg);
            return;
        }

        if (cmd != null) {
            networkReplayManager.control(id, cmd);
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        String id = WsUtil.getStringQueryParam(session, "taskId", true);
        networkReplayManager.removeTask(id);
        try {
            sessionManager.removeSession(id);
        } catch (IOException e) {
            log.error("Task {} session remove error", id, e);
        }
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

    private void initReplayTask(Session session) throws IOException {
        String id = WsUtil.getStringQueryParam(session, "taskId", true);
        sessionManager.addSession(id, session);

        List<WSNetworkMessage<?>> messages = getMessagesV2(session);
        if (messages != null) {
            NetworkReplayTask task = new NetworkReplayTask(id, messages, sessionManager);
            networkReplayManager.addTask(id, task);
        } else {
            WSNetworkMessage<String> errMsg = new WSNetworkMessage<>("error-msg", 0, "无回放数据");
            WsUtil.sendMessage(session, errMsg);
            return;
        }

    }

    private List<WSNetworkMessage<?>> getMessages(Session session) throws IOException {
        Long recordId = WsUtil.getLongQueryParam(session, "recordId", true);
        Long round = WsUtil.getLongQueryParam(session, "round", true);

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


    private List<WSNetworkMessage<?>> getMessagesV2(Session session) throws IOException {
        Long recordId = WsUtil.getLongQueryParam(session, "recordId", true);
        Long round = WsUtil.getLongQueryParam(session, "round", true);

        IReplayRecordService replayRecordService = ApplicationContext.getBean(IReplayRecordService.class);
        List<NetworkData> networkData = replayRecordService.getNetworkData(recordId, round);
        if (networkData == null || networkData.isEmpty()) {
            return null;
        }

        List<WSNetworkMessage<?>> messages = new ArrayList<>();
        for (NetworkData networkDatum : networkData) {
            double time = networkDatum.getTime();
            String type = networkDatum.getType();
            String net = networkDatum.getNet();
            String srcPlat = networkDatum.getSrcPlat();
            double srcPlatLat = networkDatum.getSrcPlatLat();
            double srcPlatLon = networkDatum.getSrcPlatLon();
            String srcComm = networkDatum.getSrcComm();
            String tgtPlat = networkDatum.getTgtPlat();
            double tgtPlatLat = networkDatum.getTgtPlatLat();
            double tgtPlatLon = networkDatum.getTgtPlatLon();
            String tgtComm = networkDatum.getTgtComm();
            double messageTime = (time * 1000);

            if (type.equals("ADD_CONN") || type.equals("REMOVE_CONN")) {
                NetworkTypology typology = new NetworkTypology();
                typology.setTime(Double.toString(time));
                if (type.equals("ADD_CONN")) {
                    typology.setAction("ADD");
                } else {
                    typology.setAction("REMOVE");
                }
                typology.setSourcePlatform(srcPlat);
                typology.setSourcePlatformLat(srcPlatLat);
                typology.setSourcePlatformLon(srcPlatLon);
                typology.setSourceDevice(srcComm);
                typology.setTargetPlatform(tgtPlat);
                typology.setTargetPlatformLat(tgtPlatLat);
                typology.setTargetPlatformLon(tgtPlatLon);
                typology.setTargetDevice(tgtComm);
                typology.setNetwork(net);

                WSNetworkMessage<NetworkTypology> message =
                        new WSNetworkMessage<>("network-typology", messageTime, typology);
                messages.add(message);
            } else if (type.equals("MSG_ROUTING")) {
                NetworkComm networkComm = new NetworkComm();
                networkComm.setTime(Double.toString(time));
                networkComm.setSourcePlatform(srcPlat);
                networkComm.setSourceDevice(srcComm);
                networkComm.setTargetPlatform(tgtPlat);
                networkComm.setTargetDevice(tgtComm);
                networkComm.setNetwork(net);
                networkComm.setConnectable("1");

                WSNetworkMessage<NetworkComm> message =
                        new WSNetworkMessage<>("network-comm", messageTime, networkComm);
                messages.add(message);
            }
        }

        return messages;
    }

    private long toMillis(String time) {
        if (time == null) {
            return 0;
        }
        return (long) (Double.parseDouble(time) * 1000);
    }

}
