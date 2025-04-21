package com.vire.generator;

import com.baomidou.mybatisplus.generator.engine.AbstractTemplateEngine;
import com.vire.config.CodeGeneratorConfig;
import com.vire.config.EnhanceFreemarkerTemplateEngine;

import java.util.Arrays;
import java.util.List;

/**
 * 代码生成工具类
 *
 * @author tangfeihong
 * @description:
 * @date 2022/8/12 11:58
 */
public class MyCodeGenerator extends CodeGenerator {

    /**
     * 临时文件保存路径,用在已经生成过代码文件时,临时保存新生成的文件,不需要直接设为空
     * <p>如 /generator</p>
     *
     * @author tangfeihong
     * @date 2022/8/15 16:09
     */
    public static String temporaryPath = "/generator";
    // public static String temporaryPath = "";

    public static void main(String[] args) {
        // 微服务模块名称/路径,从根目录出发,如不配置此项则代码生成到当前工程下
        String serviceModuleName = "/Vire-work-service/Vire-efficiency-eval-service";
        // String serviceModuleName = "";
        // 模块名称,在 com.vire.code 下新增包模块
        String packageModuleName = "";
        // 表名前缀
        List<String> tablePrefixList = Arrays.asList("ee");
        // 需要生成的表
        List<String> tables = Arrays.asList(
                "ee_data_item_info","ee_data_set_info","ee_evaluation_record","ee_evalution_data","ee_evalution_data_info","ee_indicator_data_relation"
        ,"ee_indicator_evalution_record","ee_indicator_info","ee_indicator_system","ee_indicator_system_classification","ee_indicator_system_data_set_config",
                "ee_indicator_system_evalution_record","ee_indicator_system_node","ee_operator_info","ee_weight_allocation");
        generatorCode(packageModuleName, serviceModuleName, tables, tablePrefixList);
    }

    /**
     * 自定义配置信息
     *
     * @return com.vire.generator.CodeGeneratorConfig
     * @author tangfeihong
     * @date 2022/8/12 10:57
     */
    @Override
    public CodeGeneratorConfig getConfig() {
        CodeGeneratorConfig config = super.getConfig()
                .setJdbcUrl("jdbc:mysql://127.0.0.1:3306/efficiency")
                // 除特殊情况保持默认即可
                // .setJdbcUrlParam("?serverTimezone=GMT%2B8&useUnicode=true&characterEncoding=utf8&useInformationSchema=true")
                .setJdbcUserName("root")
                .setJdbcPassword("123456")
                .setAuthor("wuql@vire.cn")
                // .enableRemoveIsPrefix()
                .setSrcMainJavaPath("/src/main/java" + temporaryPath)
                .setMapperXmlPath("/src/main/resources/mappers" + temporaryPath);
        return config;
    }

    /**
     * 自定义引擎模板
     *
     * @return com.baomidou.mybatisplus.generator.engine.AbstractTemplateEngine
     * @author tangfeihong
     * @date 2022/8/12 11:04
     */
    @Override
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

    /**
     * 自动生成代码
     *
     * @param packageModuleName 包模块配置
     * @param serviceModuleName 微服务模块名称/路径 <p>如: /Vire-work-service/Vire-mesh-service</p>
     * @param tables            需要生成的表列表
     * @param tablePrefixList   表前缀列表
     * @return void
     * @author tangfeihong
     * @date 2022/8/12 11:50
     */
    public static void generatorCode(String packageModuleName, String serviceModuleName, List<String> tables, List<String> tablePrefixList) {
        new MyCodeGenerator().autoGenerator(packageModuleName, serviceModuleName, tables, tablePrefixList);
    }
}
