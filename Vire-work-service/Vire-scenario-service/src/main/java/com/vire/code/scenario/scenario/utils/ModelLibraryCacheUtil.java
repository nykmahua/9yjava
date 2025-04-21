package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibraryVersion;
import com.vire.code.scenario.module.mapper.ModelLibraryVersionMapper;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.VcsService;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Paths;
import java.util.List;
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
     * 拷贝模型库指定版本至想定文件夹中
     *
     * @param libraryId  模型库ID
     * @param version    版本号ID
     * @param targetPath 想定文件夹中指定模型库的位置
     */
    public static void copyToTargetByVersion(Long scenarioId, Long libraryId, ModelLibraryVersion version, String targetPath) {
        if (version == null) {
            log.info("模型库版本不存在,version=null");
            throw new ServiceException("模型库版本不存在");
        }

        // 初始化targetPath目录, 使其成为Git本地仓库
        IModelLibraryService libraryService = ApplicationContext.getBean(IModelLibraryService.class);
        ModelLibrary library = libraryService.getById(libraryId);
        if (library == null || Objects.equals(library.getIsDelete(), CommonConstants.TRUE)) {
            throw new ServiceException("模型库不存在");
        }
        // 模型库版本分支的名称
        String branchName = ScenarioCacheUtil.genScenarioRemoteBranchName(scenarioId, version.getId());
        VcsService vcsService = ApplicationContext.getBean(VcsService.class);
        vcsService.initAndCheckOutBranchOnCertainCommit(library.getUniqueId(), version.getCommitHash(), branchName, targetPath);
    }

    public static ModelLibraryVersion getLatestVersion(Long libraryId) {
        IModelLibraryService libraryService = ApplicationContext.getBean(IModelLibraryService.class);
        ModelLibrary library = libraryService.getById(libraryId);
        if (library == null || Objects.equals(library.getIsDelete(), CommonConstants.TRUE)) {
            throw new ServiceException("模型库不存在");
        }
        ModelLibraryVersionMapper versionMapper = ApplicationContext.getBean(ModelLibraryVersionMapper.class);
        List<ModelLibraryVersion> versionList = versionMapper.selectList(Wrappers.lambdaQuery(ModelLibraryVersion.class)
                .eq(ModelLibraryVersion::getLibraryUniqueId, library.getUniqueId())
                .orderByDesc(ModelLibraryVersion::getId));
        // 模型库存在无版本的状态
        if (CollectionUtil.isEmpty(versionList)) {
            log.info("模型库无最新版本，library:{}", library);
            return null;
        }
        return versionList.get(0);
    }

}
