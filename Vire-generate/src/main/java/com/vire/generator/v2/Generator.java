package com.vire.generator.v2;

import cn.hutool.core.util.StrUtil;
import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.IFill;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.TemplateConfig.Builder;
import com.baomidou.mybatisplus.generator.config.builder.CustomFile;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.AbstractTemplateEngine;
import com.baomidou.mybatisplus.generator.fill.Column;
import com.google.common.collect.Lists;
import com.sun.javafx.PlatformUtil;
import com.vire.code.utils.ResourceUtils;
import com.vire.config.EnhanceFreemarkerTemplateEngine;
import com.vire.config.MyQuery;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static cn.hutool.Hutool.AUTHOR;

public class Generator {

    private static final Log logger = LogFactory.get();

    private static final String projectRuntimePath = ResourceUtils.getRuntimePath();

    private Config config;

    public void generate(String packageModuleName, String serviceModuleName, List<String> tables, List<String> tablePrefixList) {
        Assert.notEmpty(tables, "生成表列表不能为空");
        String jdbcUrlParam = StrUtil.startWith(config.getJdbcUrlParam(), "?") ? config.getJdbcUrlParam() : "?" + config.getJdbcUrlParam();
        String jdbcUrl = config.getJdbcUrl() + jdbcUrlParam;

        DataSourceConfig.Builder dataSourceConfigBuilder = new DataSourceConfig.Builder(jdbcUrl, config.getJdbcUserName(), config.getJdbcPassword())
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


    public void setConfig(Config config) {
        this.config = config;
    }

    public Config getConfig() {
        return config;
    }

    public AbstractTemplateEngine getTemplateEngine() {
        EnhanceFreemarkerTemplateEngine engine = new EnhanceFreemarkerTemplateEngine()
                .enableController()
                .enableService()
                .enableConvert()
                .enableVo()
                .enableEntity()
                .enableForm()
                .enableMapperXml();
        return engine;
    }

    public Consumer<GlobalConfig.Builder> getGlobalConfig(String serviceModuleName) {
        // 项目路径
        String projectPath = getProjectPath();
        if (StrUtil.isNotEmpty(serviceModuleName)) {
            projectPath = System.getProperty("user.dir") + serviceModuleName;
        }

        //输出路径(写到 java 目录)
        String codeOutputPath = cleanPath(projectPath + config.getSrcMainJavaPath());
        logger.debug("java 代码文件输出路径: {}", codeOutputPath);
        Consumer<GlobalConfig.Builder> consumer = builder -> builder.author(AUTHOR)
                .outputDir(codeOutputPath)
                .enableSwagger()
                .author(config.getAuthor())
                .dateType(DateType.TIME_PACK)
                .commentDate(config.getCommentDatePattern())
                .disableOpenDir();
        return consumer;
    }

    public Consumer<PackageConfig.Builder> getPackageConfig(String packageModuleName, String serviceModuleName) {
        // 项目路径
        String projectPath = getProjectPath();
        if (StrUtil.isNotEmpty(serviceModuleName)) {
            projectPath = System.getProperty("user.dir") + serviceModuleName;
        }

        // xml文件输出路径(写到 resources 目录)
        String xmlPath = cleanPath(projectPath + config.getMapperXmlPath());
        logger.debug("xml 文件输出路径输出路径: {}", xmlPath);
        Consumer<PackageConfig.Builder> consumer = builder -> builder.parent(config.getParentPackage())
                .moduleName(packageModuleName)
                .entity("entity.model")
                .service("service")
                .serviceImpl("service.impl")
                .controller("controller")
                .mapper("mapper")
                .xml("mappers")
                .pathInfo(Collections.singletonMap(OutputFile.xml, xmlPath));
        return consumer;
    }

    public Consumer<StrategyConfig.Builder> getStrategyConfig(List<String> tables, List<String> tablePrefixList) {
        Consumer<StrategyConfig.Builder> consumer = (builder -> {
            builder.addInclude(tables)
                    .addTablePrefix(tablePrefixList)

                    .controllerBuilder()
                    .enableHyphenStyle()
                    .formatFileName("%sController")
                    .enableRestStyle().
                    enableFileOverride()

                    .serviceBuilder()
                    .formatServiceImplFileName("%sServiceImpl")
                    .enableFileOverride()

                    .entityBuilder()
                    .enableLombok()
                    .enableTableFieldAnnotation()
                    .naming(NamingStrategy.underline_to_camel)
                    .columnNaming(NamingStrategy.underline_to_camel)
                    .disableSerialVersionUID()
                    .addTableFills(getDefaultTableFields())
                    .enableFileOverride()

                    .mapperBuilder()
                    .superClass(BaseMapper.class)
                    .formatMapperFileName("%sMapper")
                    .formatXmlFileName("%sMapper")
                    .enableFileOverride();
            if (getConfig().getBooleanColumnRemoveIsPrefix()) {
                builder.entityBuilder().enableRemoveIsPrefix();
            }
        });
        return consumer;
    }

    public Consumer<TemplateConfig.Builder> getTemplateConfig() {
        Consumer<Builder> consumer = builder -> builder.controller(config.getControllerTemplate())
                .service(config.getServiceTemplate())
                .serviceImpl(config.getServiceImplTemplate())
                .entity(config.getEntityTemplate())
                .mapper(config.getMapperTemplate())
                .xml(config.getXmlTemplate());
        return consumer;
    }

    public Consumer<InjectionConfig.Builder> getInjectionConfig(String packageModuleName) {
        String parentPackage = config.getParentPackage() + "." + packageModuleName;
        Map<String, Object> customMap = new HashMap<String, Object>() {{
            put("VoPkg", parentPackage + ".entity.vo");
            put("FormPkg", parentPackage + ".entity.form");
            put("ConvertPkg", parentPackage + ".entity.convert");
        }};

        Consumer<InjectionConfig.Builder> consumer = builder -> builder.customMap(customMap)
                .customFile(new CustomFile.Builder()
                        .fileName("Vo.java")
                        .packageName("entity.vo")
                        .templatePath(getConfig().getVoTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("I%sConvert.java")
                        .packageName("entity.convert")
                        .templatePath(getConfig().getConvertTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("CreateRequest.java")
                        .packageName("entity.form")
                        .templatePath(getConfig().getCreateRequestTemplate())
                        .enableFileOverride()
                        .build())
                .customFile(new CustomFile.Builder()
                        .fileName("ModifyRequest.java")
                        .packageName("entity.form")
                        .templatePath(getConfig().getModifyRequestTemplate())
                        .enableFileOverride()
                        .build());
        return consumer;
    }

    public List<IFill> getDefaultTableFields() {
        List<IFill> tableFills = Lists.newArrayList();
        tableFills.add(new Column("CREATED_TIME", FieldFill.INSERT));
        tableFills.add(new Column("UPDATED_TIME", FieldFill.INSERT_UPDATE));
        tableFills.add(new Column("CREATED_BY", FieldFill.INSERT));
        tableFills.add(new Column("UPDATED_BY", FieldFill.INSERT_UPDATE));
        return tableFills;
    }

    public String getProjectPath() {
        return StrUtil.subBefore(projectRuntimePath, "/target", true);
    }

    public String cleanPath(String filePath) {
        if (PlatformUtil.isWindows()) {
            filePath = filePath.replaceAll("/+|\\\\+", "\\\\");
        } else {
            filePath = filePath.replaceAll("/+|\\\\+", "/");
        }
        return filePath;
    }

}

