package com.vire.code.base.utils;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class FolderSync {

    private static final ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

//    public static void syncDirectory(Path srcDir, Path destDir) throws IOException, InterruptedException, ExecutionException {
//        List<Future> futures = new ArrayList<>();
//        Files.walk(srcDir).forEach(srcPath -> futures.add(executor.submit(() -> {
//            try {
//                Path destPath = destDir.resolve(srcDir.relativize(srcPath));
//                syncFile(srcPath, destPath);
//            } catch (IOException e) {
//                log.error("同步文件异常", e);
//            }
//        })));
//        executor.shutdown();
//        for (Future future : futures) {
//            future.get();
//        }
//    }

    /**
     * 同步srcDir与destDir, 适用于增量同步
     *
     * @param srcDir  源目录
     * @param destDir 目标目录
     * @throws IOException
     * @throws InterruptedException
     * @throws ExecutionException
     */
    public static void syncDirectorySerial(Path srcDir, Path destDir) throws IOException, InterruptedException, ExecutionException {
        // 复制srcDir to destDir
        Files.walk(srcDir).forEach(srcPath -> {
            try {
                Path destPath = destDir.resolve(srcDir.relativize(srcPath));
                syncFile(srcPath, destPath);
            } catch (IOException e) {
                log.error("同步文件异常", e);
            }
        });

        // 清除destDir多余的文件
        Files.walk(destDir).forEach(destPath -> {
            try {
                Path srcPath = srcDir.resolve(destDir.relativize(destPath));
                if (Files.notExists(srcPath)) {
                    // 源文件不存在，直接删除目标中的文件/目录
                    FileUtil.del(destPath);
                }
            } catch (Exception e) {
                log.error("同步文件异常", e);
            }
        });
    }

    public static void syncFile(Path srcPath, Path destPath) throws IOException {
        if (Files.isDirectory(srcPath)) {
            if (Files.notExists(destPath)) {
                Files.createDirectories(destPath);
            }
            return;
        }
        BasicFileAttributes srcAttrs = Files.readAttributes(srcPath, BasicFileAttributes.class);
        if (Files.notExists(destPath)) {
            Path parent = destPath.getParent();
            if (Files.notExists(parent)) {
                Files.createDirectories(parent);
            }
            Files.copy(srcPath, destPath);
        } else {
            BasicFileAttributes destAttrs = Files.readAttributes(destPath, BasicFileAttributes.class);
            if (srcAttrs.size() != destAttrs.size() || srcAttrs.lastModifiedTime().compareTo(destAttrs.lastModifiedTime()) > 0) {
                copyWithBufferedStream(srcPath, destPath);
            }
        }
    }

    private static void copyWithBufferedStream(Path srcPath, Path destPath) throws IOException {
        try (InputStream in = new BufferedInputStream(Files.newInputStream(srcPath));
             OutputStream out = new BufferedOutputStream(Files.newOutputStream(destPath))) {
            byte[] buffer = new byte[8192];
            int byteRead;
            while ((byteRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, byteRead);
            }
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException, ExecutionException {
//        System.out.println(Runtime.getRuntime().availableProcessors());
        StopWatch stopWatch = new StopWatch();
//        stopWatch.start();
//        syncDirectory(Paths.get("D:\\workspace_lhr\\Scenario\\outer_air_battle"), Paths.get("D:\\workspace_lhr\\Scenario\\test8"));
//        stopWatch.stop();
//        System.out.println("耗时:" + stopWatch.getLastTaskInfo().getTimeSeconds());

        stopWatch.start();
        syncDirectorySerial(Paths.get("D:\\workspace_lhr\\Scenario\\outer_air_battle"), Paths.get("D:\\workspace_lhr\\Scenario\\test9"));
        stopWatch.stop();
        System.out.println("耗时:" + stopWatch.getLastTaskInfo().getTimeSeconds());
    }
}
