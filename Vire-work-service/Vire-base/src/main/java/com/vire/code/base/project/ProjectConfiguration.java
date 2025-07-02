package com.vire.code.base.project;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "project")
@Configuration
@Data
public class ProjectConfiguration {

    private String name;

}
