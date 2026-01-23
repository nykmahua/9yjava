package com.vire.code.task;

import com.vire.code.base.config.DefaultMetaObjectHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 8:53
 */

@EnableScheduling
@SpringBootApplication(exclude = DefaultMetaObjectHandler.class)
@MapperScan(basePackages = "com.vire.code.task.mapper")
@EnableFeignClients
public class TaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskApplication.class, args);
    }

}
