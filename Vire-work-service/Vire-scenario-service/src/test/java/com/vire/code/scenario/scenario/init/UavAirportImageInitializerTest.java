package com.vire.code.scenario.scenario.init;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sun.net.httpserver.HttpServer;
import com.vire.code.base.minio.MinioConfig;
import com.vire.code.scenario.scenario.entity.model.UavAirport;
import com.vire.code.scenario.scenario.mapper.UavAirportMapper;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.messages.ErrorResponse;
import okhttp3.Headers;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.util.StreamUtils;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UavAirportImageInitializerTest {
    @TempDir
    Path temporary;

    private UavAirportMapper mapper;
    private MinioClient minio;
    private ObjectProvider<MinioClient> provider;
    private PlatformTransactionManager transactions;
    private SimpleTransactionStatus transactionStatus;
    private UavAirportImageInitializer initializer;
    private HttpServer publicImages;
    private final Map<String, byte[]> images = new HashMap<>();

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setup() throws Exception {
        mapper = mock(UavAirportMapper.class);
        minio = mock(MinioClient.class);
        provider = mock(ObjectProvider.class);
        transactions = mock(PlatformTransactionManager.class);
        transactionStatus = new SimpleTransactionStatus();
        when(provider.getIfAvailable()).thenReturn(minio);
        when(transactions.getTransaction(any())).thenReturn(transactionStatus);
        when(mapper.update(isNull(), any())).thenReturn(1);
        for (String id : Arrays.asList("4", "5")) {
            try (InputStream in = new ClassPathResource("init/uav-airport/airport-" + id + ".png").getInputStream()) {
                images.put(id, StreamUtils.copyToByteArray(in));
            }
            when(mapper.selectForUpdate(id)).thenReturn(airport(id, legacy(id)));
        }
        when(minio.getObject(any(GetObjectArgs.class))).thenAnswer(invocation -> {
            GetObjectArgs args = invocation.getArgument(0);
            return new GetObjectResponse(new Headers.Builder().build(), args.bucket(), "us-east-1", args.object(),
                    new ByteArrayInputStream(images.get(args.object().contains("airport-4/") ? "4" : "5")));
        });
        publicImages = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        publicImages.createContext("/scenario-image/", exchange -> {
            byte[] image = images.get(exchange.getRequestURI().getPath().contains("airport-4/") ? "4" : "5");
            exchange.sendResponseHeaders(200, image.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(image);
            }
        });
        publicImages.start();
        MinioConfig config = new MinioConfig();
        config.setEndpoint("http://127.0.0.1:" + publicImages.getAddress().getPort());
        initializer = new UavAirportImageInitializer(mapper, provider, config, transactions);
    }

    @AfterEach
    void close() {
        publicImages.stop(0);
    }

    @Test
    void initializesFromJarWithoutScriptsAndSecondStartupSkipsUploads() throws Exception {
        when(mapper.selectList(any())).thenReturn(Arrays.asList(airport("4", legacy("4")), airport("5", legacy("5"))));
        when(minio.statObject(any(StatObjectArgs.class))).thenThrow(missingObject());
        // 只将图片放入临时JAR，隔离父加载器，证明不依赖scripts或源码文件路径。
        Path jar = temporary.resolve("airport-init.jar");
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar))) {
            for (String id : Arrays.asList("4", "5")) {
                out.putNextEntry(new JarEntry("init/uav-airport/airport-" + id + ".png"));
                out.write(images.get(id));
                out.closeEntry();
            }
        }
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader jarOnly = new URLClassLoader(new URL[]{jar.toUri().toURL()}, null)) {
            Thread.currentThread().setContextClassLoader(jarOnly);
            initializer.run(null);
        } finally {
            Thread.currentThread().setContextClassLoader(previous);
        }
        verify(minio, times(2)).putObject(argThat(args -> "scenario-image".equals(args.bucket())
                && args.object().startsWith("uav-airport/airport-")));
        verify(mapper, times(2)).update(isNull(), argThat(wrapper -> {
            UpdateWrapper<?> update = (UpdateWrapper<?>) wrapper;
            return update.getSqlSet().startsWith("IMAGE=") && update.getSqlSegment().contains("ID")
                    && update.getSqlSegment().contains("IMAGE") && !update.getSqlSet().contains(",");
        }));
        verify(transactions).commit(transactionStatus);
        verify(transactions, never()).rollback(any());

        clearInvocations(minio, provider, transactions, mapper);
        when(mapper.selectList(any())).thenReturn(Arrays.asList(airport("4", "scenario-image/already.png"),
                airport("5", "/minioFile/scenario-image/custom.png")));
        initializer.run(null);
        verify(provider, never()).getIfAvailable();
        verifyNoInteractions(minio, transactions);
        verify(mapper, never()).update(any(), any());
    }

    @Test
    void skipsCustomAndDeletedAirportsAndReusesExistingObject() throws Exception {
        when(mapper.selectList(any())).thenReturn(Arrays.asList(airport("4", "https://example.com/custom.png"),
                airport("5", legacy("5"))));
        initializer.run(null);
        verify(minio, never()).putObject(any(PutObjectArgs.class));
        verify(mapper, never()).selectForUpdate("4");
        verify(mapper).update(isNull(), any());

        clearInvocations(provider, minio, transactions, mapper);
        when(mapper.selectList(any())).thenReturn(Collections.emptyList());
        initializer.run(null);
        verifyNoInteractions(provider, minio, transactions);
        verify(mapper, never()).insert(any());
    }

    @Test
    void uploadOrContentFailureDoesNotStartDatabaseUpdate() throws Exception {
        when(mapper.selectList(any())).thenReturn(Arrays.asList(airport("4", legacy("4")), airport("5", legacy("5"))));
        when(minio.statObject(any(StatObjectArgs.class))).thenThrow(missingObject());
        doThrow(new IOException("模拟第二张图上传失败")).when(minio).putObject(
                argThat(args -> args.object().contains("airport-5/")));
        assertThrows(IllegalStateException.class, () -> initializer.run(null));
        verify(mapper, never()).update(any(), any());
        verifyNoInteractions(transactions);

        reset(minio);
        when(minio.getObject(any(GetObjectArgs.class))).thenReturn(new GetObjectResponse(new Headers.Builder().build(),
                "scenario-image", "us-east-1", "bad.png", new ByteArrayInputStream(new byte[]{1})));
        assertThrows(IllegalStateException.class, () -> initializer.run(null));
        verify(mapper, never()).update(any(), any());
        verifyNoInteractions(transactions);
    }

    @Test
    void concurrentCustomImageIsPreservedAndFailedUpdateRollsBackTransaction() throws Exception {
        when(mapper.selectList(any())).thenReturn(Collections.singletonList(airport("4", legacy("4"))));
        when(mapper.selectForUpdate("4")).thenReturn(airport("4", "scenario-image/user-edit.png"));
        initializer.run(null);
        verify(mapper, never()).update(any(), any());
        verify(transactions).commit(transactionStatus);

        clearInvocations(transactions);
        when(mapper.selectList(any())).thenReturn(Arrays.asList(airport("4", legacy("4")), airport("5", legacy("5"))));
        when(mapper.selectForUpdate("4")).thenReturn(airport("4", legacy("4")));
        when(mapper.update(isNull(), any())).thenReturn(1, 0);
        assertThrows(IllegalStateException.class, () -> initializer.run(null));
        verify(transactions).rollback(transactionStatus);
        verify(transactions, never()).commit(any());
    }

    @Test
    void missingMinioStopsOnlyWhenInitializationIsNeeded() throws Exception {
        when(provider.getIfAvailable()).thenReturn(null);
        when(mapper.selectList(any())).thenReturn(Collections.singletonList(airport("4", legacy("4"))));
        assertThrows(IllegalStateException.class, () -> initializer.run(null));
        verifyNoInteractions(transactions, minio);
        when(mapper.selectList(any())).thenReturn(Collections.emptyList());
        initializer.run(null);
    }

    private ErrorResponseException missingObject() {
        return new ErrorResponseException(new ErrorResponse("NoSuchKey", "missing", "scenario-image",
                "missing.png", "", "", ""), null, "");
    }

    private UavAirport airport(String id, String image) {
        UavAirport airport = new UavAirport();
        airport.setId(id);
        airport.setImage(image);
        return airport;
    }

    private String legacy(String id) {
        return "/scenario-service/uav-airport/images/airport-" + id + ".png";
    }
}
