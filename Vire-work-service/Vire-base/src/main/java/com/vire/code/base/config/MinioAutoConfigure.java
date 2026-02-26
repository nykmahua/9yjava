package com.vire.code.base.config;

import com.vire.code.base.minio.MinioConfig;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.minio.XMinioClientImpl;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan(basePackages = "com.vire.code.base.minio")
@EnableConfigurationProperties(MinioConfig.class)
public class MinioAutoConfigure {

    @Bean
    @ConditionalOnProperty(prefix = "minio", name = {"endpoint", "access-key", "secret-key"})
    @ConditionalOnMissingBean
    MinioClient minioClient(MinioConfig minioConfig) {
        return MinioClient.builder()
                .endpoint(minioConfig.getEndpoint())
                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                .build();
    }

    @Bean
    @ConditionalOnBean(MinioClient.class)
    @ConditionalOnMissingBean
    XMinioClient xMinioClient(MinioClient minioClient) {
        return new XMinioClientImpl(minioClient);
    }

}
