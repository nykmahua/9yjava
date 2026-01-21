package com.vire.generator.v2;

import java.util.Arrays;
import java.util.List;

public class Main {
    private static final String AUTHOR = "xuek@vire.cn";
    private static final String SCHEMA = "EWX_CLOUD_SCENARIO_HFS";
    private static final String USERNAME = "EWX_CLOUD_SCENARIO_HFS";
    private static final String PASSWORD = "product_123456";

    private static final String MODULE_NAME = "/Vire-work-service/Vire-scenario-core-service";
    private static final String PACKAGE_NAME = "scenario";

    private static final List<String> TABLES = Arrays.asList("SCENARIO_GLOBAL_AREA_BOUNDARY_POINT","SCENARIO_GLOBAL_AREA_PLAN","SCENARIO_GLOBAL_ROUTE_PLAN","SCENARIO_GLOBAL_ROUTE_WAY_POINT");
    private static final List<String> TABLE_PREFIXES = Arrays.asList("");

    public static void main(String[] args) {
        Config config = new Config()
                .setJdbcUrl("jdbc:dm://localhost:5236/" + SCHEMA + "?schema=SYSDBA&catalog=TESTDB&characterEncoding=UTF-8&useUnicode=true&useSSL=false&serverTimezone=GMT")
                .setJdbcUserName(USERNAME)
                .setJdbcPassword(PASSWORD)
                .setAuthor(AUTHOR)
                .enableRemoveIsPrefix()
                .setSrcMainJavaPath("/src/main/java")
                .setMapperXmlPath("/src/main/resources/mappers");
        Generator generator = new Generator();
        generator.setConfig(config);
        generator.generate(PACKAGE_NAME, MODULE_NAME, TABLES, TABLE_PREFIXES);
    }
}
