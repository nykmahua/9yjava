package com.vire.code.scenario.config;

import com.vire.code.config.WebSocketConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;

/**
 * @Author: vire
 * @Description:
 * @Date: 11:18 2021/7/7
 */
@Configuration
public class MyWebSocketConfig extends WebSocketConfig {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/simulation")         //开启/bullet端点
                .setAllowedOrigins("*")         //允许跨域访问
                .withSockJS();                  //使用sockJS

    }
}
