package com.vire.code.scenario.scenario.ws;


import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ServerEndpoint("/ws/dis-simulation-sync")
@Component
public class DisSimulationSync {

    private final static SimulationManager simulationManager = new SimulationManager();

    @OnOpen
    public void onOpen(Session session) {
        Long configId = WsUtil.getLongQueryParam(session, "configId", true);
        Long userId = WsUtil.getLongQueryParam(session, "userId", true);
        simulationManager.addNode(configId, userId, session);
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        Long configId = WsUtil.getLongQueryParam(session, "configId", true);
        Long userId = WsUtil.getLongQueryParam(session, "userId", true);
        simulationManager.removeNode(configId, userId);
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        Long configId = WsUtil.getLongQueryParam(session, "configId", true);
        Long userId = WsUtil.getLongQueryParam(session, "userId", true);
        simulationManager.syncState(configId, userId, message);
    }

    public Long getNodeId() {
        return null;
    }

    @Data
    public static class Simulation {
        private Long configId;
        private List<SimulationNode> nodes;
    }

    @Data
    public static class SimulationNode {
        private Long nodeId;
        private Session session;
    }

    @Data
    public static class SimulationManager {

        private Map<Long, Simulation> simulations = new ConcurrentHashMap<>();

        public synchronized void addNode(Long configId, Long nodeId, Session session) {
            Simulation simulation = simulations.get(configId);
            if (simulation == null) {
                simulation = new Simulation();
                simulation.setConfigId(configId);
            }

            List<SimulationNode> nodes = simulation.getNodes();
            if (nodes == null) {
                nodes = new ArrayList<>();
            }

            SimulationNode node = nodes.stream()
                    .filter(n -> n.getNodeId().equals(nodeId))
                    .findFirst().orElse(null);
            if (node == null) {
                node = new SimulationNode();
            } else {
                nodes.removeIf(n -> n.getNodeId().equals(nodeId));
            }

            node.setNodeId(nodeId);
            node.setSession(session);
            nodes.add(node);
            simulation.setNodes(nodes);

            simulations.put(configId, simulation);

            log.info("节点{}加入仿真{}", nodeId, configId);
        }

        public synchronized void removeNode(Long configId, Long nodeId) {
            Simulation simulation = simulations.get(configId);
            if (simulation == null) {
                return;
            }

            List<SimulationNode> nodes = simulation.getNodes();
            if (nodes == null) {
                return;
            }

            nodes.removeIf(n -> n.getNodeId().equals(nodeId));
            log.info("节点{}退出仿真{}", configId, nodeId);

            if (nodes.isEmpty()) {
                simulations.remove(configId);
                log.info("仿真{}已结束", configId);
            }
        }

        public synchronized void syncState(Long configId, Long nodeId, String message) {
            log.info("节点{}发送消息:{}", nodeId, message);

            Simulation simulation = simulations.get(configId);
            if (simulation == null) {
                return;
            }

            List<SimulationNode> nodes = simulation.getNodes();
            if (nodes == null) {
                return;
            }

            for (SimulationNode node : nodes) {
                if (node.getNodeId().equals(nodeId)) {
                    continue;
                }
                Session session = node.getSession();
                if (session == null || !session.isOpen()) {
                    continue;
                }
                WsUtil.sendMessage(session, message);
            }
        }
    }

}
