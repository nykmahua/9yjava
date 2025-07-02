package com.vire.code.scenario.scenario.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "scenario.mode")
@Component
@Data
public class ScenarioModeConfig {
    private boolean parallel = true;
}
