package com.vire.code.scenario.plugin.util.plugin;

import com.vire.code.base.feign.TaskFeignClient;

import javax.validation.constraints.NotNull;

public class DefaultEngineManager implements EngineManager {

    private final String root;

    private final TaskFeignClient client;

    public DefaultEngineManager(String root, @NotNull TaskFeignClient client) {
        this.root = root;
        this.client = client;
    }

    @Override
    public String getRoot() {
        return this.root;
    }

    @Override
    public void startEngine() {
        client.startAll();
    }

    @Override
    public void stopEngine() {
        client.stopAll();
    }

}
