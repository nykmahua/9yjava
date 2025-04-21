package com.vire.generator;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Set;

/**
 * jar bat 脚本生成工具类
 *
 * @author vire
 * @date 2023/1/31 18:07
 */
public class MyJarBatGenerator {

    public static void main(String[] args) {
        String path = "C:\\Users\\vire\\Desktop\\C220728后端代码";

        Set<String> ignores = Sets.newHashSet();
        ignores.add("vire-xxx-service");

        List<String> commands = Lists.newArrayList();
        commands.add("-Dfile.encoding=utf-8");
        commands.add("-Dspring.cloud.nacos.discovery.namespace=C220728");
        commands.add("-Dspring.profiles.active=test");
        commands.add("-Dspring.cloud.nacos.discovery.server-addr=192.168.0.40:31848");

        JarBatGenerator.execute(path, commands, ignores);
    }

}
