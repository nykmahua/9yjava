package com.vire.code.minio.config;

import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

@Configuration
@RefreshScope
public class MinioParamConfig {


    /**
     * minio的域名地址
     */
    public static String realmAddress;

    /**
     * minio实际地址
     */
    public static String endpoint;

    /**
     * minio开启代理
     */
    public static Boolean proxyEnable;

    /**
     * minio代理地址
     */
    public static String proxyAddress;


    @Value("${minio.url.realm.address}")
    public void setRealmAddress(String realmAddress) {
        MinioParamConfig.realmAddress = realmAddress;
    }

    @Value("${minio.endpoint}")
    public void setEndpoint(String endpoint) {
        MinioParamConfig.endpoint = endpoint;
    }

    @Value("${minio.proxy.enable:false}")
    public void setProxyEnable(Boolean proxyEnable) {
        MinioParamConfig.proxyEnable = proxyEnable;
    }

    @Value("${minio.proxy.address}")
    public void setProxyAddress(String proxyAddress) {
        MinioParamConfig.proxyAddress = StrUtil.endWith(proxyAddress, "/") ? StrUtil.replaceLast(proxyAddress, "/", "") : proxyAddress;
    }
}
