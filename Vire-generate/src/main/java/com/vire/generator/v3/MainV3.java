package com.vire.generator.v3;

import com.vire.generator.v2.Config;
import com.vire.generator.v2.Generator;

import java.util.Arrays;
import java.util.List;

public class MainV3 {

    private static final String AUTHOR = "xuek@vire.cn";
    private static final String SCHEMA = "EWX_CLOUD_SCENARIO_CORE_XK";
    private static final String USERNAME = "EWX_CLOUD_SCENARIO_CORE_XK";
    private static final String PASSWORD = "product_123456";

    private static final String MODULE_NAME = "/Vire-work-service/Vire-scenario-core-service";
    private static final String PACKAGE_NAME = "scenario.core";

    private static final List<String> TABLES = Arrays.asList("SCENARIO_PLATFORM_EXTERNAL_LINK");
    private static final List<String> TABLE_PREFIXES = Arrays.asList("");

    public static void main(String[] args) {
        ConfigV3 config = (ConfigV3) new ConfigV3()
                .setJdbcUrl("jdbc:dm://localhost:5236/" + SCHEMA + "?schema=SYSDBA&catalog=TESTDB&characterEncoding=UTF-8&useUnicode=true&useSSL=false&serverTimezone=GMT")
                .setJdbcUserName(USERNAME)
                .setJdbcPassword(PASSWORD)
                .setAuthor(AUTHOR)
                .enableRemoveIsPrefix()
                .setSrcMainJavaPath("/src/main/java")
                .setMapperXmlPath("/src/main/resources/mappers");
        GeneratorV3 generator = new GeneratorV3();
        generator.setConfigV3(config);
        generator.setConfig(config);
        generator.generate(PACKAGE_NAME, MODULE_NAME, TABLES, TABLE_PREFIXES);
    }
}
