package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.LineHandler;
import cn.hutool.core.lang.Assert;
import com.vire.code.base.utils.CharsetUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.utils.RegexUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.file.SimplePathVisitor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StopWatch;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 想定zip包解析工具
 *
 * @author limeijin@vire.cn
 * @since 2024/8/29 9:08
 */
@Slf4j
public class ScenarioUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScenarioUtil.class);

    /**
     * rst文件解析正则
     */
    public static final String LINE_REGEX = "^\\.\\.\\s+\\|([^\\|]+)\\|\\s+replace::\\s+([^\\r\\n]+)$";

    /**
     * rst文件解析正则2
     */
    public static final String LINE_REGEX2 = "(^\\.\\.\\s+\\|([^\\|]+)\\|\\s+replace::\\s+)([^\\r\\n]*)$";

    /**
     * 想定封面二进制数据KEY
     */
    public static final String COVER_BYTES = "__coverBytes__";

    /**
     * 想定封面二进制数据KEY
     */
    public static final String COVER_NAME = "__coverName__";

    public static final String IMAGE_MAP_NAME = "__imageMap__";

    /**
     * txt文件后缀
     */
    public static final String TXT_SUFFIX = "txt";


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

    public static Long readScenarioZip(File file,
                                       List<Map<String, Object>> rstInfoMapList,
                                       Map<String, String> startUpTxtMap) {
        AtomicReference<Long> scenarioId = new AtomicReference<>((long) 0);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        readZip(file, (element, zipFile) -> {
            scenarioId.set(readScenarioId(element, zipFile));

            //尝试使用指定编码
            Charset charset = Charset.forName(zipFile.getEncoding());
            String name = CharsetUtil.decodeStringDefault(element.getRawName(), charset);
            readRstToMap(rstInfoMapList, element, zipFile, name);
            readStartUpTxt(startUpTxtMap, element, zipFile, name);
        });
        stopWatch.stop();
        LOGGER.info("想定解析完成,耗时:{} ms", stopWatch.getTotalTimeMillis());
        return scenarioId.get();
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
                handlerImage(map,name,zipFile);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static void handlerImage(Map<String, Object> map,String name,ZipFile zipFile) throws IOException {
        String imageStr;
        if (!map.containsKey("image") || StringUtils.isBlank(imageStr = map.get("image").toString())) {
            return;
        }
        String[] images = Arrays.stream(imageStr.split(Constants.SCENARIO_RST_TAG_SPLIT))
                .filter(StringUtils::isNotBlank).toArray(String[]::new);

        Map<String,byte[]> imageMap = new HashMap<>();
        for (int i = 0; i < images.length; i++) {
            // 第一个默认为封面
            String imagePath = images[i];
            String coverName = imagePath.substring(imagePath.lastIndexOf('/') + 1);
            //读取图片
            String rstDir = name.substring(0, name.lastIndexOf("/") + 1);
            ZipArchiveEntry coverImageEntry = zipFile.getEntry(rstDir + imagePath);
            if (coverImageEntry == null) {
                throw new ServiceException("压缩包缺少图片：" + imagePath);
            }
            byte[] imageByte;
            try (InputStream coverImageIs = zipFile.getInputStream(coverImageEntry)) {
                imageByte = IOUtils.toByteArray(coverImageIs);
            }

            if (i == 0) {
                map.put(COVER_NAME, coverName);
                map.put(COVER_BYTES, imageByte);
            } else {
                imageMap.put(coverName,imageByte);
            }
        }
        map.put(IMAGE_MAP_NAME,imageMap);
    }

    private static void readStartUpTxt(Map<String, String> startUpTxtMap, ZipArchiveEntry element, ZipFile zipFile, String name) {
        if (name.toLowerCase().endsWith(".txt")) {
            try {
                boolean isStartUpTxt = isStartUpTxt(name, "");
                if (isStartUpTxt) {
                    String[] nameSplit = name.split("/", 2);
                    Assert.isTrue(nameSplit.length == 2);

                    InputStream is = zipFile.getInputStream(element);
                    String content = IoUtil.readUtf8(is);
                    startUpTxtMap.put(nameSplit[1], content);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static Long readScenarioId(ZipArchiveEntry element, ZipFile zipFile) {
        String name = element.getName();
        if (name.contains("vire_scenario_id")) {
            try (InputStream input = zipFile.getInputStream(element)) {
                String scenarioIdStr = IOUtils.toString(input, StandardCharsets.UTF_8);
                if (StringUtils.isBlank(scenarioIdStr)) {
                    return null;
                }
                return Long.parseLong(scenarioIdStr);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return null;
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

    private static List<ZipArchiveEntry> readZip(File file, BiConsumer<ZipArchiveEntry, ZipFile> func) {
        ArrayList<ZipArchiveEntry> entryList = new ArrayList<>();
        try (ZipFile zipFile = new ZipFile(file, "UTF-8")) {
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

    @Data
    public static class ScenarioInfo {
        private String name;
        private String classification;
        private String date;
        private String group;
        private String image;
        private String tags;
        private String title;
        private String startup;
        private String summary;
        private byte[] cover;
    }

    /**
     * 将当前封面及相对路径写入导出目录，导入时沿用rst图片解析逻辑。
     */
    public static void writeExportCover(Path scenarioDir, String coverName, byte[] cover,
                                        String scenarioName, String startupFile) throws IOException {
        List<Path> rstFiles;
        try (Stream<Path> paths = Files.walk(scenarioDir)) {
            rstFiles = paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".rst"))
                    .collect(Collectors.toList());
        }

        Path rstPath = rstFiles.isEmpty() ? null : rstFiles.get(0);
        for (Path candidate : rstFiles) {
            try (InputStream input = Files.newInputStream(candidate)) {
                if (StringUtils.isNotBlank((String) readToMap(input).get("title"))) {
                    rstPath = candidate;
                    break;
                }
            }
        }
        if (rstPath == null) {
            rstPath = scenarioDir.resolve("doc/scenario.rst");
            FileUtils.writeStringToFile(rstPath.toFile(),
                    ".. |title| replace:: " + scenarioName + "\n.. |startup| replace:: " + ensureNotNull(startupFile) + "\n",
                    StandardCharsets.UTF_8);
        }

        String imagePath = "images/" + coverName;
        FileUtils.writeByteArrayToFile(rstPath.getParent().resolve(imagePath).toFile(), cover);
        List<String> lines = Files.readAllLines(rstPath, StandardCharsets.UTF_8);
        Pattern pattern = Pattern.compile(LINE_REGEX2);
        boolean hasImage = false;
        boolean hasTitle = false;
        for (int i = 0; i < lines.size(); i++) {
            Matcher matcher = pattern.matcher(lines.get(i));
            if (!matcher.find()) {
                continue;
            }
            String key = matcher.group(2);
            String value = matcher.group(3);
            if ("image".equals(key)) {
                List<String> images = Arrays.stream(value.split(Constants.SCENARIO_RST_TAG_SPLIT))
                        .filter(StringUtils::isNotBlank).collect(Collectors.toList());
                if (images.isEmpty()) {
                    images.add(imagePath);
                } else {
                    images.set(0, imagePath);
                }
                lines.set(i, matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + String.join(",", images))));
                hasImage = true;
            } else if ("title".equals(key)) {
                if (StringUtils.isBlank(value)) {
                    lines.set(i, matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + scenarioName)));
                }
                hasTitle = true;
            }
        }
        if (!hasImage) {
            lines.add(".. |image| replace:: " + imagePath);
        }
        if (!hasTitle) {
            lines.add(".. |title| replace:: " + scenarioName);
        }
        FileUtils.writeStringToFile(rstPath.toFile(), String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
    }

    public static void createScenarioInfoFromTemplate(String dir, ScenarioInfo scenarioInfo) {
        if (dir == null) {
            log.error("路径为null");
            return;
        }
        Path path = Paths.get(dir);
        if (!Files.exists(path)) {
            log.error("路径{}不存在", dir);
            return;
        }

        scenarioInfo.setClassification("非密");
        scenarioInfo.setDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        scenarioInfo.setImage("images/cover.png");

        InputStream rstTemplateInput = ScenarioUtil.class.getClassLoader().getResourceAsStream("templates/template.rst");
        try {
            assert rstTemplateInput != null;
            String template = IOUtils.toString(rstTemplateInput, StandardCharsets.UTF_8);
            template = template.replace("${name}", ensureNotNull(scenarioInfo.name));
            template = template.replace("${classification}", ensureNotNull(scenarioInfo.classification));
            template = template.replace("${date}", ensureNotNull(scenarioInfo.date));
            template = template.replace("${group}", ensureNotNull(scenarioInfo.group));
            template = template.replace("${image}", ensureNotNull(scenarioInfo.image));
            template = template.replace("${tags}", ensureNotNull(scenarioInfo.tags));
            template = template.replace("${title}", ensureNotNull(scenarioInfo.title));
            template = template.replace("${startup}", ensureNotNull(scenarioInfo.startup));
            template = template.replace("${summary}", ensureNotNull(scenarioInfo.summary));
            FileUtils.writeStringToFile(path.resolve("doc").resolve(scenarioInfo.name + ".rst").toFile(), template, StandardCharsets.UTF_8);

            byte[] cover = scenarioInfo.getCover();
            if (cover != null) {
                File coverFile = path.resolve("doc").resolve("images").resolve("cover.png").toFile();
                FileUtils.writeByteArrayToFile(coverFile, cover);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String ensureNotNull(String str) {
        if (str == null) {
            return "";
        }
        return str;
    }

    public static void modifyScenarioInfo(String rstPath, ScenarioInfo scenarioInfo) {
        try {
            Path path = Paths.get(rstPath);
            if (!Files.exists(path)) {
                throw new ServiceException("rst文件不存在");
            }

            Pattern pattern = Pattern.compile(LINE_REGEX2);
            StringBuffer sb = new StringBuffer();
            List<String> lines = FileUtils.readLines(path.toFile(), StandardCharsets.UTF_8);
            Map<String, String> variableMap = new HashMap<>();
            for (String line : lines) {
                modifyRstLine(line, sb, variableMap, pattern, scenarioInfo);
            }
            FileUtils.writeStringToFile(path.toFile(), sb.toString(), StandardCharsets.UTF_8);

            byte[] cover = scenarioInfo.getCover();
            if (cover != null) {
                String image = variableMap.get("image");
                Path imagePath = path.getParent().resolve(image).toAbsolutePath();
                FileUtils.writeByteArrayToFile(imagePath.toFile(), cover);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void modifyRstLine(String line,
                                      StringBuffer sb,
                                      Map<String, String> variableMap,
                                      Pattern pattern,
                                      ScenarioInfo scenarioInfo) {
        Matcher matcher = pattern.matcher(line);
        if (matcher.find()) {
            String prefix = matcher.group(1);
            String key = matcher.group(2);
            String value = matcher.group(3);
            String newValue = null;
            switch (key) {
                case "group":
                    newValue = scenarioInfo.getGroup();
                    break;
                case "tags":
                    newValue = scenarioInfo.getTags();
                    break;
                case "title":
                    newValue = scenarioInfo.getTitle();
                    break;
                case "startup":
                    newValue = scenarioInfo.getStartup();
                    break;
                case "summary":
                    newValue = scenarioInfo.getSummary();
            }
            if (newValue == null) {
                newValue = value;
            }
            matcher.appendReplacement(sb, prefix + newValue);
            variableMap.put(key, newValue);
        }
        matcher.appendTail(sb);
        sb.append("\n");
    }

}
