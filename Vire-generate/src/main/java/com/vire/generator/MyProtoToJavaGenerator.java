package com.vire.generator;

import com.google.common.collect.Lists;
import com.vire.generator.EntityGenerator.EntityConfig;

import java.util.List;

/**
 * proto文件转java实体
 *
 * @author vire
 * @date 2023/3/9 10:51
 */
public class MyProtoToJavaGenerator {

    public static void main(String[] args) {
        String path = "D:\\项目\\C220830应急保障\\文档\\链路计算V2\\proto2023-3-7";
        String serviceModuleName = "/Vire-work-service/Vire-linked-service";
        String packagePath = "com.vire.code.entity";
        // 忽略文件
        List<String> ignores = Lists.newArrayList("xxx");

        EntityConfig entityConfig = new EntityConfig();
        entityConfig.setServiceModuleName(serviceModuleName);
        entityConfig.setPackagePath(packagePath);
        entityConfig.enableSwagger()
                // .enableJacksonJson()
                //  .enableFastJson()
                // .enableWriteFile()
                .enableFileOverride();

        ProtoToJavaGenerator.execute(path, entityConfig, ignores);
    }
}
