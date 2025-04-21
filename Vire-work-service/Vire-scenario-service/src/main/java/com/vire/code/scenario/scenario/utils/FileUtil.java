package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.file.visitor.DelVisitor;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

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
}
