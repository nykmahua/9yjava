package com.vire.code.scenario.module.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.entity.dto.ComponentLinkInfo;
import com.vire.code.scenario.module.entity.dto.PlatformInfo;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.utils.StringUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/11 15:56
 */
public class ModelLibraryUtil {

    public static final String SET_UP_FILE_NAME = "setup.txt";

    /**
     * 根据平台的sourceFilePath判断是否为平台模型
     *
     * @param sourceFile
     * @return
     */
    public static boolean isPlatFile(String sourceFile) {
        return sourceFile.startsWith("platforms");
    }

    public static boolean isPlat(String modelType) {
        return "platform".equals(modelType);
    }

    /**
     * 获取平台模型挂载的组件的原文件
     * @param platformInfo
     * @return
     */
    public static Map<String, String> getComponentParentFileInPlatform(PlatformInfo platformInfo) {
        Map<String, String> map = new HashMap<>();
        Map<String, List<ComponentInfo>> component = platformInfo.getComponent();
        for (List<ComponentInfo> componentInfos : component.values()) {
            for (ComponentInfo componentInfo : componentInfos) {
                String module = componentInfo.getParaModule().getModule();
                String parentFile = componentInfo.getParaModule().getParentFile();
                map.put(module, parentFile);
            }
        }
        return map;
    }

    public static void delComponentToPlatform(PlatformInfo platformInfo, String moduleType, String componentCustomName) {
        String componentMapName = ComponentTypeUtil.getComponentTypeName(moduleType);
        Map<String, List<ComponentInfo>> componentMap = platformInfo.getComponent();
        if (Objects.isNull(componentMap)) {
            return;
        }
        List<ComponentInfo> componentInfos = componentMap.get(componentMapName);
        if (Objects.nonNull(componentInfos)) {
            // 找到指定的组件进行删除
            componentInfos = componentInfos.stream()
                    .filter(info -> !info.getParaModule().getModule().equals(componentCustomName))
                    .collect(Collectors.toList());
            componentMap.put(componentMapName, componentInfos);
        }

        // 移除internalLinks
        List<ComponentLinkInfo> internalLinks = platformInfo.getParaModule().getInternalLinks();
        if (CollectionUtil.isEmpty(internalLinks)) {
            return;
        }
        List<ComponentLinkInfo> tmpList = internalLinks.stream().filter(link -> !link.getReciver().equals(componentCustomName) && !link.getTrans().equals(componentCustomName)).collect(Collectors.toList());
        platformInfo.getParaModule().setInternalLinks(tmpList);
    }

    public static void dealClassification(ParaModuleVo vo, String classification) {
        if (StringUtils.isNotBlank(classification)) {
            vo.setClassification(classification);
        }
        classification = vo.getClassification();
        String[] strings = classification.split("\\.");
        if (strings.length >= 3) {
            // 取第二个
            vo.setClassificationType(strings[2]);
        } else {
            vo.setClassificationType("");
        }
        if (strings.length >= 4) {
            vo.setClassificationCategory(strings[3]);
        } else {
            vo.setClassificationCategory("");
        }
        if (strings.length >= 5) {
            vo.setClassificationKind(strings[4]);
        } else {
            vo.setClassificationKind("");
        }
    }

    public static void dealClassification(LibraryModelInfoImport vo, String classification) {
        String[] strings = classification.split("\\.");
        if (strings.length >= 3) {
            // 取第二个
            vo.setModelClassification(strings[2]);
        } else {
            vo.setModelClassification("");
        }
        if (strings.length >= 4) {
            vo.setModelTypeFir(strings[3]);
        } else {
            vo.setModelTypeFir("");
        }
        if (strings.length >= 5) {
            vo.setModelTypeSec(strings[4]);
        } else {
            vo.setModelTypeSec("");
        }
    }

    public static void dealEngineClassification(ParaModuleVo vo, String engineClassification) {
        if (StringUtils.isBlank(engineClassification)) {
            return;
        }
        String[] strings = engineClassification.split("\\.");
        if (strings.length >= 3) {
            // 取第二个
            vo.setEngineClassificationType(strings[2]);
        } else {
            vo.setEngineClassificationType("");
        }
        if (strings.length >= 4) {
            vo.setEngineClassificationCategory(strings[3]);
        } else {
            vo.setEngineClassificationCategory("");
        }
    }

    /**
     * 将平台include添加至setup.txt文件中
     *
     * @param rootPath
     * @param platRelativePath
     */
    public static void addPlatToSetUpFile(String rootPath, String platRelativePath) {
        String setupFilePath = Paths.get(rootPath, SET_UP_FILE_NAME).toAbsolutePath().toString();

        List<String> contents = new ArrayList<>();
        contents.add("include_once " + platRelativePath + FileUtil.getLineSeparator());
        FileUtil.writeLines(contents, new File(setupFilePath), StandardCharsets.UTF_8, true);
    }

    /**
     * 将平台include将setup.txt中移除
     *
     * @param rootPath
     * @param sourceFiles
     */
    public static void removePlatFromSetUpFile(String rootPath, List<String> sourceFiles) {
        if (CollectionUtil.isEmpty(sourceFiles)) {
            return;
        }
        List<String> sourceFileContents = sourceFiles.stream().map(a -> "include_once " + a).collect(Collectors.toList());
        String setupFilePath = Paths.get(rootPath, SET_UP_FILE_NAME).toAbsolutePath().toString();
        List<String> contents = FileUtil.readLines(new File(setupFilePath), StandardCharsets.UTF_8);
        List<String> targetContents = new ArrayList<>();
        for (String content : contents) {
            if (sourceFileContents.contains(content.trim())) {
                continue;
            }
            targetContents.add(content);
        }
        FileUtil.writeLines(targetContents, new File(setupFilePath), StandardCharsets.UTF_8);
    }

}
