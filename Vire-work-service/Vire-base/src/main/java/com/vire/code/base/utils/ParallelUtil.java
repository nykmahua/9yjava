package com.vire.code.base.utils;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.*;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/25 15:32
 */
@SuppressWarnings("NullableProblems")
@Slf4j
public class ParallelUtil {
    private static final AtomicInteger THREAD_NUMBER = new AtomicInteger(0);
    private static final int THREAD_POOL_SIZE = Math.min(Math.max(8, Runtime.getRuntime().availableProcessors() * 2), 64);
    private static final ExecutorService EXECUTOR_SERVICE = new ThreadPoolExecutor(THREAD_POOL_SIZE, THREAD_POOL_SIZE, 0,
            TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(THREAD_POOL_SIZE * 2), r -> {
        Thread thread = new Thread(r);
        thread.setDaemon(true);
        thread.setName("ParallelUtil-" + THREAD_NUMBER.getAndIncrement());
        return thread;
    }, new ThreadPoolExecutor.CallerRunsPolicy());


    @SneakyThrows
    public static void copyFile(Path src, Path dest) {
        List<Callable<Void>> callableList = new ArrayList<>();
        Files.walkFileTree(src, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Path relativized = src.relativize(dir);
                Files.createDirectories(dest.resolve(relativized));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Path resolved = src.relativize(file);
                callableList.add(() -> {
                    FileUtil.copy(file, dest.resolve(resolved));
                    return null;
                });
                return FileVisitResult.CONTINUE;
            }
        });

        //等待所有任务执行完成
        EXECUTOR_SERVICE.invokeAll(callableList);
    }

    public static File unzip(File file, File destDir) {
        return unzip(file, destDir, Charset.defaultCharset(), null);
    }

    public static File unzip(File file, File destDir, Function<InputStream, byte[]> decryptHandler) {
        return unzip(file, destDir, Charset.defaultCharset(), decryptHandler);
    }

    @SneakyThrows
    public static File unzip(File file, File destDir, Charset charset) {
        return unzip(file, destDir, charset, null);
    }

    @SneakyThrows
    public static File unzip(InputStream is, File destDir) {
        StopWatch watch = new StopWatch();
        watch.start();
        try (ZipInputStream zis = new ZipInputStream(is)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String path = entry.getName();
                if (FileUtil.isWindows()) {
                    // Win系统下
                    path = StrUtil.replace(path, "*", "_");
                }
                final File outItemFile = FileUtil.file(destDir, path);
                if (entry.isDirectory()) {
                    outItemFile.mkdirs();
                } else {
                    InputStream in = new BufferedInputStream(zis);
                    FileUtil.writeFromStream(in, outItemFile, false);
                }
            }
        }
        watch.stop();
        log.info("unzip completed in {} seconds", watch.getTotalTimeSeconds());
        return destDir;
    }

    @SneakyThrows
    public static File unzip(File file, File destDir, Charset charset, Function<InputStream, byte[]> decryptHandler) {
        StopWatch watch = new StopWatch();
        watch.start();
        try (ZipFile zipFile = new ZipFile(file, charset.name())) {
            ArrayList<Future<Void>> futures = new ArrayList<>();

            Enumeration<ZipArchiveEntry> em = zipFile.getEntries();
            while (em.hasMoreElements()) {
                ZipArchiveEntry zipEntry = em.nextElement();
                Future<Void> future = submit(() -> {
                    //尝试使用指定编码
                    String path = CharsetUtil.decodeStringDefault(zipEntry.getRawName(), charset);
                    if (FileUtil.isWindows()) {
                        // Win系统下
                        path = StrUtil.replace(path, "*", "_");
                    }
                    final File outItemFile = FileUtil.file(destDir, path);
                    if (zipEntry.isDirectory()) {
                        // 目录
                        //noinspection ResultOfMethodCallIgnored
                        outItemFile.mkdirs();
                    } else {
                        InputStream in = zipFile.getInputStream(zipEntry);
                        if (decryptHandler != null) {
                            byte[] bytes = decryptHandler.apply(in);
                            FileUtil.writeBytes(bytes, outItemFile);
                        } else {
                            // 文件
                            FileUtil.writeFromStream(in, outItemFile, false);
                        }
                    }
                    return null;
                });
                futures.add(future);
            }
            awaitAll(futures);
        }
        watch.stop();
        log.info("unzip completed in {} seconds", watch.getTotalTimeSeconds());
        return destDir;
    }

    public static File zip(File file, File destZipFile, Charset charset, boolean withSrc) {
        return zip(destZipFile, charset, withSrc, (f) -> true, file);
    }

    public static File zip(String file, String destZipFile) {
        return zip(new File(file), new File(destZipFile), Charset.defaultCharset(), true);
    }

    public static File zip(String file, String destZipFile, boolean withSrc) {
        return zip(new File(file), new File(destZipFile), Charset.defaultCharset(), withSrc);
    }

    @SneakyThrows
    public static File zip(File destZipFile, Charset charset, boolean withSrc, Predicate<File> filter, File... files) {
        zip(Files.newOutputStream(destZipFile.toPath()), charset, withSrc, filter, files);
        return destZipFile;
    }

    @SneakyThrows
    public static void zip(OutputStream outputStream, Charset charset, boolean withSrc, Predicate<File> filter, File... files) {
        StopWatch watch = new StopWatch();
        watch.start();
        try (BufferedOutputStream bos = IoUtil.toBuffered(outputStream);
             ZipArchiveOutputStream zipOutputStream = new ZipArchiveOutputStream(bos)) {
            ParallelScatterZipCreator zipCreator = new ParallelScatterZipCreator(EXECUTOR_SERVICE);
            byte[] bytes = new byte[0];
            for (File file : files) {
                Path basePath = Paths.get(file.getAbsolutePath());
                List<Path> collect;
                try (Stream<Path> stream = Files.walk(basePath)) {
                    collect = stream
                            .filter(path -> filter.test(path.toFile()))
                            .collect(Collectors.toList());
                }
                Path rootPath;
                if (withSrc) {
                    rootPath = basePath.getParent();
                } else {
                    rootPath = basePath;
                }
                for (Path path : collect) {
                    Path relativized = rootPath.relativize(path);
                    if (Files.isDirectory(path)) {
                        ZipArchiveEntry zipArchiveEntry = new ZipArchiveEntry(relativized.toString().replace("\\", "/") + "/");
                        zipArchiveEntry.setMethod(ZipArchiveEntry.STORED);
                        zipCreator.addArchiveEntry(zipArchiveEntry, () -> new ByteArrayInputStream(bytes));
                    } else {
                        ZipArchiveEntry zipArchiveEntry = new ZipArchiveEntry(relativized.toString().replace("\\", "/"));
                        zipArchiveEntry.setMethod(ZipArchiveEntry.DEFLATED);
                        BufferedInputStream inputStream = new BufferedInputStream(Files.newInputStream(path));
                        zipCreator.addArchiveEntry(zipArchiveEntry, () -> inputStream);
                    }
                }
            }
            zipOutputStream.setEncoding(charset.name());
            zipOutputStream.setFallbackToUTF8(true);
            writeTo(zipCreator, zipOutputStream);
        }
        watch.stop();
        log.info("zip completed in {} seconds", watch.getTotalTimeSeconds());
    }

    /**
     * 去掉原来关闭线程池部分代码，以便重复利用线程池
     */
    @SneakyThrows
    @SuppressWarnings("unchecked")
    private static void writeTo(ParallelScatterZipCreator zipCreator, ZipArchiveOutputStream targetStream) {
        try {
            Deque<Future<ScatterZipOutputStream>> futures = (Deque<Future<ScatterZipOutputStream>>) ReflectUtil.getFieldValue(zipCreator, "futures");
            awaitAll(futures);

            ReflectUtil.setFieldValue(zipCreator, "compressionDoneAt", System.currentTimeMillis());

            for (final Future<? extends ScatterZipOutputStream> future : futures) {
                ScatterZipOutputStream scatterStream = future.get();
                scatterStream.zipEntryWriter().writeNextZipEntry(targetStream);
            }
            Deque<ScatterZipOutputStream> streams = (Deque<ScatterZipOutputStream>) ReflectUtil.getFieldValue(zipCreator, "streams");
            for (final ScatterZipOutputStream scatterStream : streams) {
                scatterStream.close();
            }
            ReflectUtil.setFieldValue(zipCreator, "scatterDoneAt", System.currentTimeMillis());
        } finally {
            ReflectUtil.invoke(zipCreator, "closeAll");
        }
    }

    @SneakyThrows
    public static <T> Future<T> submit(Callable<T> callableList) {
        return EXECUTOR_SERVICE.submit(callableList);
    }

    public static <T> void awaitAll(Collection<Future<T>> futureList) {
        boolean failed = false;
        for (final Future<?> future : futureList) {
            if (failed) {
                future.cancel(true);
            }
            try {
                future.get();
            } catch (Exception e) {
                failed = true;
                if (!(e instanceof InterruptedException)) {
                    log.error("等待出现错误", e);
                }
            }
        }
    }

}
