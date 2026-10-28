package com.vire.code.scenario;

import com.vire.code.base.config.DefaultMetaObjectHandler;
import com.vire.code.scenario.scenario.rmi.RmiServer;
import com.vire.code.utils.SpringContextUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Arrays;
import java.util.Objects;

/**
 * 仿真系统启动入口
 *
 * @author vire
 */
@EnableFeignClients(basePackages = {
        "com.vire.code.scenario.module.feign"
})
@EnableDiscoveryClient
@MapperScan(basePackages = {
        "com.vire.code.scenario.module.mapper",
        "com.vire.code.scenario.scenario.mapper",
        "com.vire.code.scenario.common.mapper",
        "com.vire.code.scenario.reviewer.mapper",
        "com.vire.code.scenario.version.mapper",
        "com.vire.code.scenario.plugin.mapper",
        "com.vire.code.scenario.scenario.weapon.mapper",
        "com.vire.code.scenario.experiment.mapper",
        "com.vire.code.scenario.elevation.mapper"
})
@SpringBootApplication(exclude = DefaultMetaObjectHandler.class)
@EnableScheduling
@EnableAsync
@Import({SpringContextUtils.class})
public class ScenarioApplication {

    public static void main(String[] args) {
        if (args.length > 0 && Objects.equals(args[0], "rmi")) {
            String[] rmiArgs = Arrays.copyOfRange(args, 1, args.length);
            RmiServer.main(rmiArgs);
            return;
        }
        SpringApplication.run(ScenarioApplication.class, args);
    }
}
