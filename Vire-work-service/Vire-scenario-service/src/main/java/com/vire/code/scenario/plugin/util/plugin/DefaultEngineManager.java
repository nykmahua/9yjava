package com.vire.code.scenario.plugin.util.plugin;

import com.vire.code.base.feign.TaskFeignClient;
import org.apache.commons.lang.StringUtils;

import javax.validation.constraints.NotNull;
import java.nio.file.Paths;

public class DefaultEngineManager implements EngineManager {

    private final String root;

    private final TaskFeignClient client;

    public DefaultEngineManager(String root, @NotNull TaskFeignClient client) {
        if (StringUtils.isBlank(root)) {
            root = Paths.get("").toAbsolutePath().normalize().toString();
        }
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
