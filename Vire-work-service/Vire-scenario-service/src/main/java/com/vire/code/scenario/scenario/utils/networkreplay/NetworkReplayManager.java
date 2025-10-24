package com.vire.code.scenario.scenario.utils.networkreplay;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class NetworkReplayManager {

    private Map<String, NetworkReplayTask> tasks = new HashMap<>();

    public void addTask(String taskId, NetworkReplayTask task) {
        task.init();
        tasks.put(taskId, task);
    }

    public void removeTask(String taskId) {
        NetworkReplayTask task = tasks.get(taskId);
        if (task != null) {
            task.stopTask();
            task.complete();
            tasks.remove(taskId);
        }
    }

    public void control(String taskId, NetworkReplayCommand command) {
        NetworkReplayCommand.Command cmd = command.getCommand();
        NetworkReplayTask task = tasks.get(taskId);
        switch (cmd) {
            case START:
                task.startTask();
                break;
            case PAUSE:
                task.pauseTask();
                break;
            case STOP:
                task.stopTask();
                break;
            case RESET:
                task.resetTask();
                break;
            case CHANGE_SPEED:
                task.changeSpeed(command.getSpeed());
                break;
        }
    }

}
