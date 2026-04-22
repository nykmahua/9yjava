package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.ParallelUtil;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.rmi.ServerException;
import java.util.*;

@Slf4j
public class ScenarioFormatTransferUtil {

    public static Path importTo(Path srcZipPath, String type) throws IOException {
        File srcZipFile = srcZipPath.toFile();
        if (!srcZipFile.exists()) {
            throw new ServiceException("File not found: " + srcZipFile.getAbsolutePath());
        }

        if (!"txt".equals(type)) {
            File scenarioCacheUuidPath = ScenarioCacheUtil.getScenarioCacheUuidPath();
            // 解压后的目录
            File unzip = ParallelUtil.unzip(srcZipPath.toFile(), scenarioCacheUuidPath, StandardCharsets.UTF_8);
            File[] files = unzip.listFiles();
            if (files == null || files.length <= 0) {
                throw new ServiceException("上传的想定压缩包存在多个根文件夹");
            }
            String srcPath = files[0].getAbsolutePath();

            File scenarioCacheUuidPathTarget = ScenarioCacheUtil.getScenarioCacheUuidPath();
            Path targetPath = Paths.get(scenarioCacheUuidPathTarget.toString(), files[0].getName());
            FileUtil.mkdir(targetPath);

            if (type.equals("xml")) {
                Path srcfile = Paths.get(srcPath);
                boolean hasTxtFile = Files.list(srcfile)
                        .filter(Files::isRegularFile)
                        .anyMatch(path -> path.getFileName().toString().toLowerCase().endsWith(".xml"));
                if (!hasTxtFile) {
                    throw new ServiceException("上传文件缺少" + type);
                }
                ScenarioNativeUtil.getInstance().ImportXmlFile2(srcPath, "");
            } else if (type.equals("doc")) {
                String strfile = srcPath + "\\" + "allPlatform.doc";
                File file = new File(strfile);
                if (!file.exists() && !file.isFile()) {
                    throw new ServiceException("上传文件缺少" + type);
                }
                String startUpFileName = getStartUpFile(srcZipPath);
                String aStartFilePath = Paths.get(srcPath, startUpFileName).toString();
                ScenarioNativeUtil.getInstance().ImportDocFile2(aStartFilePath, "");
            } else if (type.equals("csv")) {
                String strfile = srcPath + "\\" + "allPlatform.csv";
                File file = new File(strfile);
                if (!file.exists() && !file.isFile()) {
                    throw new ServiceException("上传文件缺少" + type);
                }
                String startUpFileName = getStartUpFile(srcZipPath);
                String aStartFilePath = Paths.get(srcPath, startUpFileName).toString();
                ScenarioNativeUtil.getInstance().ImportCsvFile2(aStartFilePath, targetPath.toAbsolutePath().toString());
            }
            Path targetZipPath = CommonUtil.getTmpPath("scenario", UUID.fastUUID().toString(true), srcZipPath.getFileName().toString());
            Files.createDirectories(targetZipPath.getParent());
            ParallelUtil.zip(srcPath, targetZipPath.toAbsolutePath().toString());
            return targetZipPath;
        } else {
            try (ZipFile zipFile = new ZipFile(srcZipPath.toFile());) {
                Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();
                String rootDir = null;
                boolean hasTxtFile = false;
                while (entries.hasMoreElements()) {
                    ZipArchiveEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (!hasTxtFile && name.endsWith(".txt")) {
                        hasTxtFile = true;
                    }
                    String[] splits = StringUtils.split(name, "/");
                    if (splits.length > 0) {
                        if (rootDir != null && !splits[0].equals(rootDir)) {
                            throw new ServiceException("上传的想定压缩包存在多个根文件夹");
                        }
                        rootDir = splits[0];
                    }
                }
                if (!hasTxtFile) {
                    throw new ServerException("上传的压缩包不包含脚本文件");
                }
            }
            return srcZipPath;
        }
    }

    public static String getStartUpFile(Path tmpPath) {
        String originalFilename = tmpPath.getFileName().toString();
        //rst描述文件信息
        List<Map<String, Object>> rstInfoMapList = new ArrayList<>();
        //启动文件信息
        Map<String, String> startUpTxt = new HashMap<>();
        //读取压缩包信息
        ScenarioUtil.readScenarioZip(tmpPath.toFile(), rstInfoMapList, startUpTxt);
        Set<String> startUpTxtFileNameSet = startUpTxt.keySet();
        if (startUpTxtFileNameSet.isEmpty()) {
            throw new ServiceException("解析不到启动文件");
        }

        Map<String, Object> scenarioInfo;

        scenarioInfo = rstInfoMapList.stream().filter(m -> StringUtils.isNotEmpty((CharSequence) m.get("title"))).findFirst().orElseGet(() -> {
            Map<String, Object> map = new HashMap<>();
            log.info("没有找到rst文件，默认为上传文件名：{}", originalFilename);
            //设置默认值
            String title;
            title = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
            map.put("title", title);
            log.info("生成默认值：{}", map);
            return map;
        });
        List<String> list = new ArrayList<>(startUpTxtFileNameSet);
        list.sort(String::compareTo);
        String defaultStartup = (String) scenarioInfo.get("startup");
        if (StringUtils.isEmpty(defaultStartup) || !list.contains(defaultStartup)) {
            //优先选择含有end_time的文件,其次使用第一个txt文件
            defaultStartup = list.stream()
                    .filter(name -> startUpTxt.get(name).contains("end_time"))
                    .findFirst()
                    .orElseGet(() -> list.get(0));
        }
        return defaultStartup;
    }

    /**
     * @param srcPath         想定目录, 下一级目录为根目录
     * @param type            想定需要转换的类型
     * @param startupFileName 想定使用的启动文件
     * @param linkList        想定关联的模型库
     * @return
     */
    public static String exportTo(String srcPath, String type, String startupFileName, List<String> linkList) {
        if (!linkList.isEmpty()) {
            for (String libraryPath : linkList) {
                Path path = Paths.get(srcPath, libraryPath, ".git");
                FileUtils.deleteQuietly(path.toFile());
            }
        }
        if (!type.equals("txt")) {
            File tmpModelLibraryDir = ScenarioCacheUtil.getScenarioCacheUuidPath();
            try {
                FileUtil.mkdir(tmpModelLibraryDir);

                boolean move = false;
                if ("xml".equals(type)) {
                    if (!linkList.isEmpty()) {
                        for (String libraryPath : linkList) {
                            Path path = Paths.get(srcPath, libraryPath);
                            FileUtil.move(path.toFile(), tmpModelLibraryDir, true);
                        }
                        move = true;
                    }
                }

                // 转换格式

                if (type.equals("xml")) {
                    ScenarioNativeUtil.getInstance().ExportXmlFile2(srcPath, "");
                } else if (type.equals("doc")) {
                    ScenarioNativeUtil.getInstance().ExportDocFile2(Paths.get(srcPath, startupFileName).toString());
                } else if (type.equals("csv")) {
                    ScenarioNativeUtil.getInstance().ExportCsvFile2(Paths.get(srcPath, startupFileName).toString());
                }

                if (move) {
                    // 将拷贝出去的模型库文件拷贝回来
                    FileUtil.copyContent(FileUtil.file(tmpModelLibraryDir), FileUtil.file(srcPath), true);
                }

                return srcPath;
            } finally {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(tmpModelLibraryDir.toPath());
            }
        } else {
            // 如果为txt格式，则不进行转换
            return srcPath;
        }
    }

    public static void normalizeZipFile(Path srcZipPath) throws IOException {
        File source = srcZipPath.toFile();
        if (!source.exists()) {
            throw new ServiceException("文件不存在");
        }

        ZipFile zipFile;
        try {
            zipFile = new ZipFile(source, "UTF-8");
        } catch (IOException e) {
            log.info("使用UTF-8编码解压失败，尝试使用GBK", e);
            try {
                zipFile = new ZipFile(source, "GBK");
            } catch (IOException ex) {
                log.error("使用GBK编码解压失败", ex);
                throw new ServiceException("解压失败");
            }
        }

        boolean hasMultipleFiles = false;
        Map<String, Boolean> dirMap = new HashMap<>();
        try (ZipFile zf = zipFile) {
            Enumeration<ZipArchiveEntry> entries = zf.getEntries();
            while (entries.hasMoreElements()) {
                ZipArchiveEntry entry = entries.nextElement();
                String name = entry.getName();
                String[] splits = StringUtils.split(name, "/");
                if (splits.length > 0) {
                    String dir = splits[0];
                    if (dirMap.size() > 1) {
                        hasMultipleFiles = true;
                        break;
                    }
                    dirMap.put(dir, true);
                }
            }
        } catch (IOException e) {
            log.error("解压失败", e);
            throw new ServiceException("解压失败");
        }

        if (!hasMultipleFiles) {
            return;
        }

        Path outputPath = srcZipPath.getParent().resolve(UUID.randomUUID() + ".zip");
        try (ZipArchiveInputStream zIn = new ZipArchiveInputStream(Files.newInputStream(srcZipPath));
             ZipArchiveOutputStream zOut = new ZipArchiveOutputStream(Files.newOutputStream(outputPath))) {
            ZipArchiveEntry entry;
            while ((entry = zIn.getNextZipEntry()) != null) {
                String name = entry.getName();
                ZipArchiveEntry newEntry = new ZipArchiveEntry("project/" + name);
                zOut.putArchiveEntry(newEntry);
                IOUtils.copy(zIn, zOut);
                zOut.closeArchiveEntry();
            }
            zOut.finish();
        }

        Files.move(outputPath, srcZipPath, StandardCopyOption.REPLACE_EXISTING);
    }
}
