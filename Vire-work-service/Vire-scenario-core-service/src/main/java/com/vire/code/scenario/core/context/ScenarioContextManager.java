package com.vire.code.scenario.core.context;


import java.util.concurrent.ConcurrentHashMap;

public class ScenarioContextManager {

    private static final ConcurrentHashMap<String, ScenarioContext> MAP =
            new ConcurrentHashMap<>();

    public static ScenarioContext create(String requestId) {
        ScenarioContext ctx = new ScenarioContext();
        ctx.setRequestId(requestId);
        MAP.put(requestId, ctx);
        return ctx;
    }

    public static ScenarioContext get(String requestId) {
        return MAP.get(requestId);
    }

    public static void remove(String requestId) {
        MAP.remove(requestId);
    }
}
