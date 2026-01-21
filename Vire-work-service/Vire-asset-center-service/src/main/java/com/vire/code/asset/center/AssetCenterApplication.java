package com.vire.code.asset.center;

import com.vire.code.utils.SpringContextUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableDiscoveryClient
@MapperScan(basePackages = {
        "com.vire.code.asset.center.mapper"
})
@SpringBootApplication
@EnableScheduling
@EnableAsync
@Import({SpringContextUtils.class})
public class AssetCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssetCenterApplication.class,args);
    }
}
