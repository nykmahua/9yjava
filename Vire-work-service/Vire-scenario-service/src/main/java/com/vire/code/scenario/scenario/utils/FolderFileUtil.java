package com.vire.code.scenario.scenario.utils;

import lombok.SneakyThrows;
import lombok.var;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

public class FolderFileUtil {

    @SneakyThrows
    public static void mergeFolders(Path source1, Path source2, Path target) {
        copyFolderWithRename(source1, target);
        copyFolderWithRename(source2, target);
    }

    public static void delFolder(Path folder) {
        try {
            var paths = Files.walk(folder).sorted((p1, p2) -> p2.compareTo(p1)).collect(Collectors.toList());
            for (Path path : paths) {
                if (Files.isRegularFile(path)) {
                    Files.delete(path);
                } else if (Files.isDirectory(path)) {
                    Files.delete(path);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SneakyThrows
    public static void copyFolderWithRename(Path source, Path target) {
        if (!Files.exists(target)) {
            Files.createDirectories(target);
        }

        try (var stream = Files.list(source)){
            stream.forEach(child -> {
                try {
                    Path targetChild = target.resolve(child.getFileName());
                    if (Files.isRegularFile(child)) {
                        String fileStr = child.toString();
                        if (fileStr.contains(".rst")) {
                            String line = fileLine(child.toString());
                            fileReplace(child.toString(), line + 1);
                        }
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

    private static String fileLine(String filepath) {
        String useText = null;
        try {

            List<String> lines = Files.readAllLines(Paths.get(filepath), StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).contains(".. |title|")) {
                    useText = lines.get(i);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return useText;
    }

    private static void fileReplace(String filepath, String newContent) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(filepath), StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).contains(".. |title|")) {
                    lines.set(i, newContent);
                    break;
                }
            }
            Files.write(Paths.get(filepath), lines, StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SneakyThrows
    public static void copyFolderNew(Path source, Path target) {
        if (!Files.exists(target)) {
            Files.createDirectories(target);
        }

        try (var stream = Files.list(source)){
            stream.forEach(child -> {
                try {
                    Path targetChild = target.resolve(child.getFileName());
                    if (Files.isRegularFile(child)) {
                        Path renameTargetPath = getRenameTargetPath(targetChild);
                        Files.copy(child, renameTargetPath, StandardCopyOption.REPLACE_EXISTING);
                    } else if (Files.isDirectory(child)) {
                        copyFolderWithRename(child, targetChild);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }


}
