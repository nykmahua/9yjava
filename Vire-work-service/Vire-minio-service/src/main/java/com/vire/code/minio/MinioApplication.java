package com.vire.code.minio;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 文件服务
 *
 * @author vire
 * @date 2021/5/31 11:45
 */
@EnableFeignClients
@MapperScan(basePackages = "com.vire.code.minio.mapper")
@EnableDiscoveryClient
@SpringBootApplication
public class MinioApplication {
    public static void main(String[] args) {
        SpringApplication.run(MinioApplication.class, args);
    }
}
