package com.vire.code.scenario.scenario.init;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.vire.code.base.minio.MinioConfig;
import com.vire.code.scenario.scenario.entity.model.UavAirport;
import com.vire.code.scenario.scenario.mapper.UavAirportMapper;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 建表迁移后，首次启动将JAR内的初始化图片上传到MinIO。
 * 只条件更新旧图片地址，不创建机场、不读写点位、不覆盖自定义图片。
 */
@Component
@DependsOn("autoMigration")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class UavAirportImageInitializer implements ApplicationRunner {
    private static final Logger LOG = LoggerFactory.getLogger(UavAirportImageInitializer.class);
    private static final String BUCKET = "scenario-image";
    private static final String LEGACY_PREFIX = "/scenario-service/uav-airport/images/airport-";
    private static final Map<String, String> IMAGE_HASHES = new LinkedHashMap<>();

    static {
        IMAGE_HASHES.put("4", "b06068f3ea4f19271b6da6ddad4ac529798f130bf61fd98b3bb026a814256dab");
        IMAGE_HASHES.put("5", "4b6e8848a2c8ec05b28ad07c9fd54860ad2d6baeffbf794c0660907b30118ae8");
    }

    private final UavAirportMapper airportMapper;
    private final ObjectProvider<MinioClient> minioProvider;
    private final MinioConfig minioConfig;
    private final TransactionTemplate transaction;

    public UavAirportImageInitializer(UavAirportMapper airportMapper, ObjectProvider<MinioClient> minioProvider,
                                      MinioConfig minioConfig, PlatformTransactionManager transactionManager) {
        this.airportMapper = airportMapper;
        this.minioProvider = minioProvider;
        this.minioConfig = minioConfig;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        List<UavAirport> candidates = airportMapper.selectList(new QueryWrapper<UavAirport>()
                        .in("ID", IMAGE_HASHES.keySet()).orderByAsc("ID"))
                .stream().filter(airport -> legacyImage(airport.getId()).equals(airport.getImage()))
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            LOG.info("无人机机场图片无需初始化，保留现有图片和点位");
            return;
        }
        MinioClient minio = minioProvider.getIfAvailable();
        if (minio == null || minioConfig.getEndpoint() == null) {
            throw new IllegalStateException("无人机机场图片尚未初始化，请配置可用的MinIO后重启服务");
        }
        Map<String, String> replacements = new LinkedHashMap<>();
        try {
            // 所有图片上传且验证可读后才更新数据库，上传失败不会留下半组图片地址。
            for (UavAirport airport : candidates) {
                replacements.put(airport.getId(), uploadAndVerify(minio, airport.getId()));
            }
        } catch (Exception e) {
            throw new IllegalStateException("无人机机场图片初始化失败，数据库图片地址未修改；检查MinIO后重启可安全重试", e);
        }
        Integer updated = transaction.execute(status -> {
            int count = 0;
            for (UavAirport candidate : candidates) {
                UavAirport current = airportMapper.selectForUpdate(candidate.getId());
                if (current == null || !legacyImage(candidate.getId()).equals(current.getImage())) {
                    // 上传期间被删除或改为自定义图片时，尊重用户最新配置。
                    continue;
                }
                int changed = airportMapper.update(null, new UpdateWrapper<UavAirport>()
                        .eq("ID", candidate.getId()).eq("IMAGE", legacyImage(candidate.getId()))
                        .set("IMAGE", replacements.get(candidate.getId())));
                if (changed != 1) {
                    throw new IllegalStateException("无人机机场图片条件更新失败，本次数据库更新已回滚，可重启重试");
                }
                count += changed;
            }
            return count;
        });
        LOG.info("无人机机场图片初始化完成，更新图片字段{}条，点位数据未修改", updated);
    }

    private String uploadAndVerify(MinioClient minio, String id) throws Exception {
        String digest = IMAGE_HASHES.get(id);
        byte[] image;
        try (InputStream in = new ClassPathResource("init/uav-airport/airport-" + id + ".png").getInputStream()) {
            image = StreamUtils.copyToByteArray(in);
        }
        require(digest.equals(sha256(image)), "JAR内的机场初始化图片校验失败");
        String object = "uav-airport/airport-" + id + "/" + digest + ".png";
        boolean exists = true;
        try {
            minio.statObject(StatObjectArgs.builder().bucket(BUCKET).object(object).build());
        } catch (ErrorResponseException e) {
            if (!"NoSuchKey".equals(e.errorResponse().code()) && !"NoSuchObject".equals(e.errorResponse().code())) {
                throw e;
            }
            exists = false;
        }
        if (!exists) {
            try (InputStream in = new ByteArrayInputStream(image)) {
                minio.putObject(PutObjectArgs.builder().bucket(BUCKET).object(object)
                        .stream(in, image.length, -1).contentType("image/png").build());
            }
        }
        try (InputStream in = minio.getObject(GetObjectArgs.builder().bucket(BUCKET).object(object).build())) {
            require(digest.equals(sha256(StreamUtils.copyToByteArray(in))), "MinIO机场图片内容校验失败");
        }
        // 使用已有scenario-image公开读策略，不生成或存储临时签名URL。
        HttpURLConnection http = (HttpURLConnection) new URL(minioConfig.getEndpoint().replaceAll("/+$", "")
                + "/" + BUCKET + "/" + object).openConnection();
        http.setConnectTimeout(10000);
        http.setReadTimeout(15000);
        try {
            require(http.getResponseCode() == 200, "MinIO机场图片不能匿名读取");
            try (InputStream in = http.getInputStream()) {
                require(digest.equals(sha256(StreamUtils.copyToByteArray(in))), "MinIO公开图片内容校验失败");
            }
        } finally {
            http.disconnect();
        }
        return BUCKET + "/" + object;
    }

    private static String legacyImage(String id) {
        return LEGACY_PREFIX + id + ".png";
    }

    private static String sha256(byte[] bytes) throws Exception {
        StringBuilder result = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            result.append(String.format("%02x", value & 0xff));
        }
        return result.toString();
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
