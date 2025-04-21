package com.vire.code.base.config;

import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/2 10:40
 */
@EnableFeignClients(basePackages = "com.vire.code.base.feign")
public class FeignAutoConfiguration {

}
