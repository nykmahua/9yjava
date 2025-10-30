package com.vire.code.scenario.scenario.utils.networkreplay;

import com.vire.code.scenario.scenario.entity.vo.WSNetworkMessage;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class NetworkReplayTask extends Thread {

    private final WsSessionManager sessionManager;

    private final String taskId;

    private final List<WSNetworkMessage<?>> messages;
    private int msgIndex;

    private double currentTime;
    private final double endTime;

    private boolean completed;
    private boolean paused;
    @Getter
    private boolean running;

    private double speed = 1.0;
    private double interval;


    public NetworkReplayTask(String taskId, List<WSNetworkMessage<?>> messages, WsSessionManager sessionManager) {
        this.taskId = taskId;
        this.messages = messages;
        this.endTime = messages.get(messages.size() - 1).getTime();
        this.sessionManager = sessionManager;
    }

    public synchronized void init() {
        // 发送初始化消息
        NetworkInitData initData = new NetworkInitData();
        initData.setTotalTime(endTime);
        WSNetworkMessage<NetworkInitData> initMessage = new WSNetworkMessage<>("init", 0, initData);
        sessionManager.sendMessage(this.taskId, initMessage);

        log.info("Task {} initialized", taskId);
    }

    public synchronized void startTask() {
        if (this.running) {
            if (paused) {
                paused = false;
            }
            return;
        }

        this.running = true;
        this.paused = false;
        this.interval = 1000;

        this.start();

        log.info("Task {} started", this.taskId);
    }

    public synchronized void stopTask() {
        this.running = false;

        log.info("Task {} stopped", this.taskId);
    }

    public synchronized void pauseTask() {
        this.paused = true;

        log.info("Task {} paused", this.taskId);
    }

    public synchronized void resetTask() {
        this.running = true;
        this.paused = true;

        this.speed = 1;
        this.currentTime = 0;

        this.interval = 1000;

        this.msgIndex = 0;

        log.info("Task {} reset", this.taskId);
    }

    public synchronized void complete() {
        this.completed = true;
    }

    public synchronized void changeSpeed(double speed) {
        this.speed = speed;

        interval = 1000 / this.speed;

        log.info("Task {} changed speed to {}", taskId, this.speed);
    }

    @Override
    public void run() {
        while (!completed) {
            if (!running || paused) {
                advanceTime();
                continue;
            }

            for (int i = msgIndex; i < messages.size(); i++) {
                WSNetworkMessage<?> message = messages.get(i);
                if (currentTime >= message.getTime()) {
                    sessionManager.sendMessage(this.taskId, message);
                    msgIndex = i + 1;
                }
            }

            // 循环播放
            if (msgIndex > messages.size() - 1) {
                loopPlayback();
            }

            advanceTime();
        }
        log.info("Task {} completed", this.taskId);
    }

    private synchronized void advanceTime() {
        if (!completed && running && !paused) {
            WSNetworkMessage<Long> advanceTimeMessage = new WSNetworkMessage<>("advance-time", currentTime, null);
            sessionManager.sendMessage(this.taskId, advanceTimeMessage);

            currentTime += 1000;
        }
        try {
            sleep((long) interval);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private synchronized void loopPlayback() {
        msgIndex = 0;
        currentTime = 0;
        WSNetworkMessage<String> loopMsg = new WSNetworkMessage<>("loop", 0, null);
        sessionManager.sendMessage(this.taskId, loopMsg);
    }

}
