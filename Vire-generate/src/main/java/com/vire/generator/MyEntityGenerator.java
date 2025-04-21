package com.vire.generator;

import com.vire.generator.EntityGenerator.EntityConfig;

/**
 * 自定义实体生成工具
 *
 * @author vire
 * @date 2023/3/9 10:45
 */
public class MyEntityGenerator {

    public static void main(String[] args) {
        String fileDescription = "接收机受到的互调干扰VO";
        String fileName = "MarginResult";
        String serviceModuleName = "/Vire-work-service/Vire-plan-service";
        String packagePath = "com.vire.code.entity.vo.matrix.children";

        EntityConfig entityConfig = new EntityConfig(fileDescription, fileName, serviceModuleName, packagePath);
        entityConfig
                // .enableJacksonJson()
                .enableFastJson()
                .enableSwagger();
        // .enableWriteFile()
        // .enableFileOverride();

        entityConfig.newField().setFieldName("surfaceDistance").setFieldComment("地表距离").setJsonProperty("R0").setFieldType(Double.class).enableRequire();
        entityConfig.newField().setFieldName("maxMargin").setFieldComment("最大干扰余量").setJsonProperty("maxMargin").setFieldType(Double.class);
        entityConfig.newField().setFieldName("recvFrequency").setFieldComment("接收机频率").setJsonProperty("recvFrequency").setFieldType(Double.class);
        entityConfig.newField().setFieldName("transGain").setFieldComment("发射机天线增益").setJsonProperty("transGain").setFieldType(Double.class);
        entityConfig.newField().setFieldName("recvID").setFieldComment("接收机ID").setJsonProperty("recvID").setFieldType(String.class);
        entityConfig.newField().setFieldName("transID").setFieldComment("发射机ID").setJsonProperty("transID").setFieldType(String.class);

        // entityConfig.newField().enableRequire().setFieldName("imJamMarginRecdVec52").setFieldComment("五阶二型互调").setJsonProperty("IMJamMarginRecdVec52").setFieldType("List<IMJamMarginRecdVo>");
        EntityGenerator.execute(entityConfig, Boolean.TRUE);
    }
}
