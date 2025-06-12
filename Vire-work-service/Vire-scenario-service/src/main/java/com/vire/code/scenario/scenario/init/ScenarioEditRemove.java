package com.vire.code.scenario.scenario.init;

import com.vire.code.scenario.scenario.service.ScenarioEditCacheDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ScenarioEditRemove implements ApplicationRunner {

    @Autowired
    private ScenarioEditCacheDbManager scenarioEditCacheDbManager;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        scenarioEditCacheDbManager.clearCurrentUnAvailableRecord();
    }
}
