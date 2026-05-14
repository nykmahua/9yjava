package com.vire.code.base.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.vire.code.exception.ServiceException;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Optional;
import java.util.stream.Stream;

public class FileUtils {

    public static String getFolderPath(String rootDir,String folderName) {
        // 1.校验目录是否合法
        if (!FileUtil.exist(rootDir) || !FileUtil.isDirectory(rootDir)) {
            throw new ServiceException("根目录不存在或非文件夹:" + rootDir);
        }
        // 2.优先检查根目录下直接子目录
        File targetFolder = FileUtil.file(rootDir,folderName);
        if (FileUtil.exist(targetFolder) && FileUtil.isDirectory(targetFolder)) {
            return targetFolder.getAbsolutePath();
        }
        // 递归查找所有子目录
        return FileUtil.loopFiles(rootDir,FileUtil::isDirectory)
                .stream()
                .filter(dir -> folderName.equals(dir.getName()))
                .findFirst()
                .map(File::getAbsolutePath)
                .orElse(null);
    }

    public static String getFolderPathV2(String rootDir,String folderName) throws IOException {
        Path rootPath = Paths.get(rootDir);
        try(Stream<Path> paths = Files.walk(rootPath)) {
            Optional<Path> result = paths.filter(Files::isDirectory)
                    .filter(path -> path.getFileName().toString().equals(folderName))
                    .findFirst();
            if (result.isPresent()) {
                return result.get().toAbsolutePath().toString();
            }
        }
        return null;
    }

    /**
     * 判断文件是否存在后缀
     * @param fileName 文件名
     * @return true | false
     */
    public static boolean hasFileSuffix(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return false;
        }
        String pureFileName = FileUtil.getName(fileName);
        return StrUtil.contains(pureFileName,StrUtil.DOT)
                && !StrUtil.startWith(pureFileName,StrUtil.DOT);
    }

    public static String getFileSuffix(MultipartFile multipartFile) {
        if (ObjectUtil.isNull(multipartFile)) {
            throw new ServiceException("文件为空");
        }
        String originalFilename = multipartFile.getOriginalFilename();
        return FileUtil.extName(originalFilename);
    }

    public static String uploadTemp(MultipartFile file) throws IOException {
        Path tempPath = getTempPath();
        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename)) {
            throw new ServiceException("文件名称为空");
        }
        String tempFilePath = tempPath.resolve(originalFilename).toAbsolutePath().toString();
        file.transferTo(new File(tempFilePath));
        return tempFilePath;
    }

    public static Path getTempPath() {
        return Paths.get(getTempDir());
    }

    public static String getTempDir() {
        return System.getProperty("java.io.tmpdir");
    }

    public static String readTxtFileContent(MultipartFile file) throws Exception {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
        )) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append(System.lineSeparator());
            }
        }
        return content.toString();
    }

    public static String readTxtPathAsString(Path setupPath) throws IOException {
        byte[] bytes = Files.readAllBytes(setupPath);
        return new String(bytes,StandardCharsets.UTF_8);
    }

    /**
     * 复制源目录下所有文件及子目录 到 目标目录
     * @param sourcePath 源文件夹路径
     * @param targetPath 目标文件夹路径
     */
    public static void copyAllFile(String sourcePath, String targetPath) throws IOException {
        Path source = Paths.get(sourcePath);
        Path target = Paths.get(targetPath);
        // 如果目标不存在，自动创建
        if (!Files.exists(target)) {
            Files.createDirectories(target);
        }
        // 便利所有源目录所有文件/文件夹
        Files.walkFileTree(source,new SimpleFileVisitor<Path>() {
            @Override
            public @NotNull FileVisitResult preVisitDirectory(@NotNull Path dir, @NotNull BasicFileAttributes attrs) throws IOException {
                // 计算目标目录路径
                Path targetDir = target.resolve(source.relativize(dir));
                // 如果目标目录不存在，创建它
                if (!Files.exists(targetDir)) {
                    Files.createDirectories(targetDir);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public @NotNull FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                Path targetFile = target.resolve(source.relativize(file));
                Files.copy(file,targetFile,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.COPY_ATTRIBUTES);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
