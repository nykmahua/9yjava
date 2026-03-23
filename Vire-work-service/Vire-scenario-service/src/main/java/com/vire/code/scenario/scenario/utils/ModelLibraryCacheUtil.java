package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.io.FileUtil;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.VcsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/19 13:54
 */
@Slf4j
public class ModelLibraryCacheUtil {

    private static final String COMMON_FILE_TMP_PATH = Paths.get(FileUtil.getTmpDirPath(), "scenario").toAbsolutePath().toString();

    private static final String MODEL_LIBRARY_REGISTRY_DIR = "modelLibraryRegistry";
    private static final String MODEL_LIBRARY_VERSION_DIR = "modelLibraryVersionCache";


    public static String getLocalRegistry(Long libraryId) {
        IModelLibraryService libraryService = ApplicationContext.getBean(IModelLibraryService.class);
        ModelLibrary library = libraryService.getById(libraryId);
        if (library == null || Objects.equals(library.getIsDelete(), CommonConstants.TRUE)) {
            throw new ServiceException("模型库不存在");
        }
        VcsService vcsService = ApplicationContext.getBean(VcsService.class);
        String registryPath = Paths.get(COMMON_FILE_TMP_PATH, MODEL_LIBRARY_REGISTRY_DIR, libraryId + "_" + library.getUniqueId()).toString();
        vcsService.initPull(library.getUniqueId(), registryPath);
        return registryPath;
    }

    /**
     * 拷贝模型库至想定文件夹中
     *
     * @param libraryPath 模型库目录
     * @param targetPath  想定文件夹中指定模型库的位置
     */
    public static void copyToTarget(String libraryPath, String targetPath) {
        File libraryDir = new File(libraryPath);
        File targetDir = new File(targetPath);

        try {
            FileUtils.copyDirectory(libraryDir, targetDir);
        } catch (IOException e) {
            log.error("copyToTarget error:", e);
            throw new ServiceException("模型库复制失败");
        }
    }

}
