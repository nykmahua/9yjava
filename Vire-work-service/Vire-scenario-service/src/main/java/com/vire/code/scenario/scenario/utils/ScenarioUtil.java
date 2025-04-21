package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.LineHandler;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.UUID;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.RegexUtils;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.utils.SeekableInMemoryByteChannel;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.file.SimplePathVisitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

/**
 * 想定zip包解析工具
 *
 * @author limeijin@vire.cn
 * @since 2024/8/29 9:08
 */
public class ScenarioUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScenarioUtil.class);

    /**
     * rst文件解析正则
     */
    public static final String LINE_REGEX = "^\\.\\.\\s+\\|([^\\|]+)\\|\\s+replace::\\s+([^\\r\\n]+)$";
    /**
     * 想定封面二进制数据KEY
     */
    public static final String COVER_BYTES = "__coverBytes__";

    /**
     * 想定封面二进制数据KEY
     */
    public static final String COVER_NAME = "__coverName__";

    /**
     * txt文件后缀
     */
    public static final String TXT_SUFFIX = "txt";

    /**
     * 想定本地缓存目录
     */
    private static final String SCENARIO_CACHE_PATH_PARENT = Paths.get(FileUtil.getTmpDirPath(), "scenarioCache").toAbsolutePath().toString();

    public static File getScenarioCachePath() {
        return new File(SCENARIO_CACHE_PATH_PARENT, UUID.fastUUID().toString(true));
    }

    public static Map<String, Object> readToMap(InputStream is) {
        HashMap<String, Object> map = new HashMap<>();
        Pattern pattern = Pattern.compile(LINE_REGEX);
        IoUtil.readUtf8Lines(is, (LineHandler) line -> {
            List<String> allGroups = RegexUtils.getAllGroups(pattern, line);
            if (allGroups.size() == 3) {
                map.put(allGroups.get(1), allGroups.get(2));
            }
        });
        return map;
    }

    public static void readScenarioZip(byte[] zipBytes,
                                       List<Map<String, Object>> rstInfoMapList,
                                       Map<String, String> startUpTxtMap) {
        readZip(zipBytes, (element, zipFile) -> {
            String name = element.getName();
            readRstToMap(rstInfoMapList, element, zipFile, name);
            readStartUpTxt(startUpTxtMap, element, zipFile, name);
        });
        LOGGER.info("想定解析完成");
    }

    public static void readScenarioZipFile(String zipFilePath,
                                           List<Map<String, Object>> rstInfoMapList,
                                           Map<String, String> startUpTxtMap) {
        try (ZipFile file = new ZipFile(zipFilePath);) {
            readZip(file, (element, zipFile) -> {
                String name = element.getName();
                readRstToMap(rstInfoMapList, element, zipFile, name);
                readStartUpTxt(startUpTxtMap, element, zipFile, name);
            });
            LOGGER.info("想定解析完成");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void readRstToMap(List<Map<String, Object>> rstInfoMapList, ZipArchiveEntry element, ZipFile zipFile, String name) {
        if (!element.isDirectory() && name.endsWith(".rst")) {
            try {
                InputStream inputStream = zipFile.getInputStream(element);
                Map<String, Object> map = readToMap(inputStream);
                rstInfoMapList.add(map);

                LOGGER.info("找到一个rst文件：{}，解析内容：{}", name, map);

                //封面图
                String imagePath = (String) map.get("image");

                if (imagePath != null) {
                    //封面名称
                    String coverName = imagePath.substring(imagePath.lastIndexOf('/') + 1);
                    map.put(COVER_NAME, coverName);
                    //读取图片
                    String rstDir = name.substring(0, name.lastIndexOf("/"));
                    String splitCh = !rstDir.endsWith("/") && !rstDir.startsWith("/") ? "/" : "";
                    ZipArchiveEntry coverImageEntry = zipFile.getEntry(rstDir + splitCh + imagePath);
                    InputStream coverImageIs = zipFile.getInputStream(coverImageEntry);
                    map.put(COVER_BYTES, IOUtils.toByteArray(coverImageIs));
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static void readStartUpTxt(Map<String, String> startUpTxtMap, ZipArchiveEntry element, ZipFile zipFile, String name) {
        if (name.toLowerCase().endsWith(".txt")) {
            try {
                InputStream is = zipFile.getInputStream(element);
                String content = IoUtil.readUtf8(is);
                boolean isStartUpTxt = isStartUpTxt(name, content);
                if (isStartUpTxt) {
                    String[] nameSplit = name.split("/", 2);
                    Assert.isTrue(nameSplit.length == 2);
                    startUpTxtMap.put(nameSplit[1], content);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }


    public static Map<String, String> readTxtLocal(String localPath) {

        HashMap<String, String> map = new HashMap<>();
        File root = new File(localPath);
        FileUtil.walkFiles(root, f -> {
            if (!f.isDirectory() && TXT_SUFFIX.equalsIgnoreCase(FileUtil.getSuffix(f))) {
                String content = FileUtil.readUtf8String(f);
                String relativizePath = getRelativizePath(root, f, true);
                map.put(relativizePath, content);
            }
        });
        return map;
    }


    public static String getRelativizePath(File root, File file, boolean includeRoot) {
        root = includeRoot ? root.getParentFile() : root;
        return root.toURI().relativize(file.toURI()).getPath();
    }

    /**
     * 读取txt内容，以文件名为key，txt内容为value,当value为null时，删除
     */
    public static void updateLocalTxt(String localPath, Map<String, String> txtData) {
        File root = new File(localPath);

        txtData.forEach((path, content) -> {
            File file = new File(root.getParent(), path);
            if (content == null) {
                //value为null，表示删除
                FileUtil.del(file);
                return;
            }
            //新增或修改内容
            FileUtil.writeUtf8String(content, file);
        });
    }

    private static List<ZipArchiveEntry> readZip(byte[] zipBytes, BiConsumer<ZipArchiveEntry, ZipFile> func) {
        SeekableInMemoryByteChannel seekable = new SeekableInMemoryByteChannel(zipBytes);
        ArrayList<ZipArchiveEntry> entryList = new ArrayList<>();
        try (ZipFile zipFile = new ZipFile(seekable, "GBK")) {

            Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();
            while (entries.hasMoreElements()) {
                ZipArchiveEntry element = entries.nextElement();
                entryList.add(element);
            }
            if (entryList.size() == 0) {
                throw new ServiceException("压缩包不能为空");
            }
            String[] splitPath = entryList.get(0).getName().split("/", 2);
            String projectName = splitPath[0];
            boolean inValid = entryList.stream().anyMatch(e -> !e.getName().startsWith(projectName + "/"));
            if (inValid) {
                throw new ServiceException("根目录只能包含一个文件夹");
            }
            for (ZipArchiveEntry entry : entryList) {
                func.accept(entry, zipFile);
            }
        } catch (IOException e) {
            LOGGER.error("打开压缩包失败", e);
            throw new ServiceException("解压失败");
        }
        return entryList;
    }

    private static List<ZipArchiveEntry> readZip(ZipFile zipFile, BiConsumer<ZipArchiveEntry, ZipFile> func) {
        ArrayList<ZipArchiveEntry> entryList = new ArrayList<>();
        Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();
        while (entries.hasMoreElements()) {
            ZipArchiveEntry element = entries.nextElement();
            entryList.add(element);
        }
        if (entryList.size() == 0) {
            throw new ServiceException("压缩包不能为空");
        }
        String[] splitPath = entryList.get(0).getName().split("/", 2);
        String projectName = splitPath[0];
        boolean inValid = entryList.stream().anyMatch(e -> !e.getName().startsWith(projectName + "/"));
        if (inValid) {
            throw new ServiceException("根目录只能包含一个文件夹");
        }
        for (ZipArchiveEntry entry : entryList) {
            func.accept(entry, zipFile);
        }
        return entryList;
    }

    /**
     * 文本内容是否为启动文件: 项目下根目录下txt即为可选启动文件
     */
    public static boolean isStartUpTxt(String path, String txtContent) {
        return path.split("/").length == 2 && path.toLowerCase().endsWith(".txt");
    }

    public static List<String> readStartUpTxtListLocal(String localPath) {
        ArrayList<String> list = new ArrayList<>();
        File root = new File(localPath);

        FileUtil.walkFiles(Paths.get(root.toURI()), 1, new SimplePathVisitor() {
            @Override
            public FileVisitResult visitFile(Path filePath, BasicFileAttributes attrs) throws IOException {
                File file = filePath.toFile();
                if (file.isDirectory() || !file.getName().toLowerCase().endsWith(".txt")) {
                    return FileVisitResult.CONTINUE;
                }
                String content = FileUtil.readString(file, StandardCharsets.UTF_8);
                String path = getRelativizePath(root, file, true);
                boolean isStartUp = ScenarioUtil.isStartUpTxt(path, content);
                if (isStartUp) {
                    path = getRelativizePath(root, file, false);
                    list.add(path);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        list.sort(String::compareTo);
        return list;
    }

}
