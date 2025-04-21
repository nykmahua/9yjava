package com.vire.code.base.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author limeijin@vire.cn
 * @since 2024/10/24 10:27
 */
@EnableFeignClients
@ComponentScan(basePackages = "com.vire.code.base.automigration")
public class MigrationAutoConfigure {

}
