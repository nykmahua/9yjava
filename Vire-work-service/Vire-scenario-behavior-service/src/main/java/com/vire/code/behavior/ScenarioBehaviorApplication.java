package com.vire.code.behavior;

import com.vire.code.base.config.DefaultMetaObjectHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 仿真系统启动入口
 *
 * @author liujie
 */
@SpringBootApplication(exclude = DefaultMetaObjectHandler.class)
@MapperScan(basePackages = {
        "com.vire.code.behavior.mapper"
})
@EnableDiscoveryClient
@EnableScheduling
@EnableAsync
public class ScenarioBehaviorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScenarioBehaviorApplication.class, args);
    }
}
