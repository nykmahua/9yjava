package com.vire.generator.v3;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.TemplateConfig;
import com.baomidou.mybatisplus.generator.config.builder.CustomFile;
import com.vire.generator.v2.Config;
import com.vire.generator.v2.Generator;
import com.vire.generator.v2.XQuery;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GeneratorV3 extends Generator {

    private ConfigV3 configV3;

    public ConfigV3 getConfigV3() {
        return configV3;
    }

    public void setConfigV3(ConfigV3 configV3) {
        this.configV3 = configV3;
    }

    public void generate(String packageModuleName, String serviceModuleName, List<String> tables, List<String> tablePrefixList) {
        Assert.notEmpty(tables, "生成表列表不能为空");
        String jdbcUrlParam = StrUtil.startWith(configV3.getJdbcUrlParam(), "?") ? configV3.getJdbcUrlParam() : "?" + configV3.getJdbcUrlParam();
        String jdbcUrl = configV3.getJdbcUrl() + jdbcUrlParam;

        DataSourceConfig.Builder dataSourceConfigBuilder = new DataSourceConfig.Builder(jdbcUrl, configV3.getJdbcUserName(), configV3.getJdbcPassword())
                .databaseQueryClass(XQuery.class);

        FastAutoGenerator.create(dataSourceConfigBuilder)
                .templateEngine(getTemplateEngine())
                .globalConfig(getGlobalConfig(serviceModuleName))
                .packageConfig(getPackageConfig(packageModuleName, serviceModuleName))
                .strategyConfig(getStrategyConfig(tables, tablePrefixList))
                .templateConfig(getTemplateConfig())
                .injectionConfig(getInjectionConfig(packageModuleName))
                .execute();
    }

    @Override
    public Consumer<TemplateConfig.Builder> getTemplateConfig() {
        Consumer<TemplateConfig.Builder> consumer = builder -> builder.controller(configV3.getControllerTemplate())
                .service(configV3.getServiceTemplate())
                .serviceImpl(configV3.getServiceImplTemplate())
                .entity(configV3.getEntityTemplate())
                .mapper(configV3.getMapperTemplate())
                .xml(configV3.getXmlTemplate());
        return consumer;
    }

    @Override
    public Consumer<InjectionConfig.Builder> getInjectionConfig(String packageModuleName) {
        String parentPackage = configV3.getParentPackage() + "." + packageModuleName;
        Map<String, Object> customMap = new HashMap<String, Object>() {{
            put("VoPkg", parentPackage + ".entity.vo");
            put("FormPkg", parentPackage + ".entity.form");
        }};

        Consumer<InjectionConfig.Builder> consumer = builder -> builder.customMap(customMap)
                .customFile(new CustomFile.Builder()
                        .fileName("VO.java")
                        .packageName("entity.vo")
                        .templatePath(getConfig().getVoTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("InfoVO.java")
                        .packageName("entity.vo")
                        .templatePath(getConfig().getInfoVOTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("SaveRequest.java")
                        .packageName("entity.form")
                        .templatePath(getConfig().getCreateRequestTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("SearchRequest.java")
                        .packageName("entity.form")
                        .templatePath(getConfig().getSearchRequestTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("DeleteRequest.java")
                        .packageName("entity.form")
                        .templatePath(getConfig().getDeleteRequestTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("EditRequest.java")
                        .packageName("entity.form")
                        .templatePath(getConfig().getModifyRequestTemplate())
                        .enableFileOverride()
                        .build());
        return consumer;
    }

    public ConfigV3 getConfig() {
        return configV3;
    }
}
