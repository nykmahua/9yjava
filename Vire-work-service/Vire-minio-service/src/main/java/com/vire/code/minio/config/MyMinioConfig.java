package com.vire.code.minio.config;

import cn.hutool.core.io.IoUtil;
import com.vire.code.config.MinioConfig;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author vire
 * @date 2021/5/8 0008 9:51
 */
@Component
@Configuration
@Slf4j
public class MyMinioConfig extends MinioConfig {

    /**
     * 需要直接访问的buckets
     */
    public List<String> directReadBuckets;


    @Value("${minio.directReadBuckets:model-resource,scenario-image}")
    public void setDirectReadBuckets(String directReadBucketsStr) {
        directReadBuckets = Arrays.stream(directReadBucketsStr.split(","))
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toList());

        MinioClient client = minioClient();
        try {
            InputStream is = new ClassPathResource("config/readOnlyPolicyTemplate.json").getInputStream();
            String template = IoUtil.readUtf8(is);
            for (String bucketName : directReadBuckets) {
                boolean bucketExists = client.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
                if (!bucketExists) {
                    client.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                }
                String config = template.replace("${bucketName}", bucketName);
                SetBucketPolicyArgs policyArgs = SetBucketPolicyArgs.builder()
                        .bucket(bucketName)
                        .config(config)
                        .build();
                client.setBucketPolicy(policyArgs);
            }
        } catch (Exception e) {
            log.error("设置直接访问bucket失败!!!");
        }

    }

}
