package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.file.visitor.DelVisitor;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/5 15:32
 */
public class FileUtil {

    public static void deleteDirectoryForce(Path path) {
        if (Files.notExists(path)) {
            return;
        }
        try {
            if (cn.hutool.core.io.FileUtil.isDirectory(path)) {
                Files.walkFileTree(path, new DelVisitor() {
                    @Override
                    public @NotNull FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                        File file1 = file.toFile();
                        if (!file1.canWrite()) {
                            file1.setWritable(true);
                        }
                        return super.visitFile(file, attrs);
                    }

                    @Override
                    public @NotNull FileVisitResult postVisitDirectory(Path dir, IOException e) throws IOException {
                        return super.postVisitDirectory(dir, e);
                    }
                });
            } else {
                Files.delete(path);
            }
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * 判断两个文件是否相等
     * @see cn.hutool.core.io.FileUtil#contentEqualsIgnoreEOL(File, File, Charset)
     * @return
     */
    public static boolean contentEquals(File file1, File file2) {
        Charset charset = StandardCharsets.UTF_8;
        boolean file1Exists = file1.exists();
        if (file1Exists != file2.exists()) {
            return false;
        }

        if (!file1Exists) {
            // 两个文件都不存在，返回true
            return true;
        }

        if (file1.isDirectory() || file2.isDirectory()) {
            // 不比较目录
            throw new IORuntimeException("Can't compare directories, only files");
        }

        if (cn.hutool.core.io.FileUtil.equals(file1, file2)) {
            // 同一个文件
            return true;
        }

        Reader input1 = null;
        Reader input2 = null;
        try {
            input1 = cn.hutool.core.io.FileUtil.getReader(file1, charset);
            input2 = cn.hutool.core.io.FileUtil.getReader(file2, charset);
            return contentEqualsIgnoreEOL(input1, input2);
        } finally {
            IoUtil.close(input1);
            IoUtil.close(input2);
        }
    }

    private static boolean contentEqualsIgnoreEOL(Reader input1, Reader input2) throws IORuntimeException {
        final BufferedReader br1 = IoUtil.getReader(input1);
        final BufferedReader br2 = IoUtil.getReader(input2);

        try {
            String line1 = br1.readLine();
            String line2 = br2.readLine();
            // 将前后的空白字符去掉
            line1 = line1 == null ? null : line1.trim();
            line2 = line2 == null ? null : line2.trim();
            while (line1 != null && line1.equals(line2)) {
                line1 = br1.readLine();
                line2 = br2.readLine();
            }
            return Objects.equals(line1, line2);
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }
}
