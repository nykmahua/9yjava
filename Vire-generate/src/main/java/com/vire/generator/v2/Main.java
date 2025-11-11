package com.vire.generator.v2;

import java.util.Arrays;
import java.util.List;

public class Main {
    private static final String AUTHOR = "hefs@vire.cn";
    private static final String SCHEMA = "EWX_CLOUD_SCENARIO_HFS";
    private static final String USERNAME = "EWX_CLOUD_SCENARIO_HFS";
    private static final String PASSWORD = "product_123456";

    private static final String MODULE_NAME = "/Vire-work-service/Vire-evaluate-service";
    private static final String PACKAGE_NAME = "evaluate";

    private static final List<String> TABLES = Arrays.asList("EE_ORIGIN_DATA_SET", "EE_ORIGIN_DATA_INFO", "EE_ORIGIN_DATA", "EE_CONVERTER");
    private static final List<String> TABLE_PREFIXES = Arrays.asList("EE", "MM");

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
