package com.vire.code.scenario.scenario.utils;

import lombok.SneakyThrows;
import lombok.var;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Collectors;

public class FolderFileUtil {

    @SneakyThrows
    public static void mergeFolders(Path source1, Path source2, Path target) {
        copyFolderWithRename(source1, target);
        copyFolderWithRename(source2, target);
    }

    @SneakyThrows
    public static void delFolder(Path folder) {
        var paths = Files.walk(folder).sorted((p1, p2) -> p2.compareTo(p1)).collect(Collectors.toList());
        for (Path path : paths) {
            if (Files.isRegularFile(path)) {
                Files.delete(path);
            } else if (Files.isDirectory(path)) {
                Files.delete(path);
            }
        }
    }

    @SneakyThrows
    private static void copyFolderWithRename(Path source, Path target) {
        if (!Files.exists(target)) {
            Files.createDirectories(target);
        }

        try (var stream = Files.list(source)){
            stream.forEach(child -> {
                try {
                    Path targetChild = target.resolve(child.getFileName());
                    if (Files.isRegularFile(child)) {
                        Path renameTargetPath = getRenameTargetPath(targetChild);
                        Files.copy(child, renameTargetPath, StandardCopyOption.COPY_ATTRIBUTES);
                    } else if (Files.isDirectory(child)) {
                        copyFolderWithRename(child, targetChild);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

    private static Path getRenameTargetPath(Path targetFile) {
        if (!Files.exists(targetFile)) {
            return targetFile;
        }
        String fileName = targetFile.getFileName().toString();
        String prefix = fileName;
        String suffix = "";
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex > 0) {
            prefix = fileName.substring(0, dotIndex);
            suffix = fileName.substring(dotIndex);
        }
        int count = 1;
        Path newTargetFile;
        do {
            String newFileName = prefix + "_" + count + suffix;
            newTargetFile = targetFile.getParent().resolve(newFileName);
            count ++;
        } while (Files.exists(newTargetFile));
        return newTargetFile;
    }


}
