package com.vire.code.scenario.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.stereotype.Component;

@Component
public class LocalInfoUtil {

    @Autowired
    private InetUtils inetUtils;

    @Value(value = "${server.port}")
    private String port;

    /**
     * 获取服务的IP和端口
     *
     * @return
     */
    public LocalServerInfo getLocalServerInfo() {
        String ipAddress = inetUtils.findFirstNonLoopbackHostInfo().getIpAddress();
        return new LocalServerInfo(ipAddress, port);
    }

    /**
     * 获取当前服务的唯一标识
     *
     * @return
     */
    public String localServerUnique() {
        return getLocalServerInfo().plain();
    }


    @Data
    @AllArgsConstructor
    public static class LocalServerInfo {
        private String ip;
        private String port;

        public String plain() {
            return ip + ":" + port;
        }

        public static String plain(String ip, int port) {
            return ip + ":" + port;
        }
    }
}
