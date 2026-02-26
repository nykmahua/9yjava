package com.vire.code.scenario.scenario.utils;

import cn.hutool.cache.CacheUtil;
import cn.hutool.cache.impl.TimedCache;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.config.GlobalConst;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.ParallelUtil;
import com.vire.code.base.utils.XZipUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibraryVersion;
import com.vire.code.scenario.module.mapper.ModelLibraryVersionMapper;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.VcsService;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.ScenarioEditCache;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.mapper.ScenarioEditCacheMapper;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.service.ScenarioEditCacheDbManager;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/26 10:37
 */
@Slf4j
public class ScenarioCacheUtil {

    private static final AtomicInteger counter = new AtomicInteger(0);
    private static final Path cacheCopyPath = Paths.get(FileUtil.getTmpDirPath(), "scenarioCacheCopy");
    /**
     * 打开的想定基本信息缓存
     * key: scenarioEditId
     * value: OpenScenarioInfo
     */
    private static final ConcurrentHashMap<String, OpenScenarioInfo> scenarioInfoCache = new ConcurrentHashMap<>();

    /**
     * 锁定超时60分钟
     */
    private static final Long LOCK_TIMEOUT = 600_000L;
    private static final TimedCache<String, Object> lockMap = CacheUtil.newTimedCache(LOCK_TIMEOUT);

    /**
     * 想定本地缓存目录
     */
    private static final Path SCENARIO_CACHE_PATH_PARENT = Paths.get(FileUtil.getTmpDirPath(), "scenarioCache").toAbsolutePath();

    /**
     * 获取一个想定缓存目录
     */
    public static File getScenarioCacheUuidPath() {
        File dir = SCENARIO_CACHE_PATH_PARENT.resolve(UUID.fastUUID().toString(true)).toFile();
        try {
            FileUtils.forceMkdir(dir);
        } catch (IOException e) {
            log.error("临时目录创建失败", e);
            throw new ServiceException("临时目录创建失败");
        }
        return dir;
    }

    static {
        try {
            log.info("删除想定缓存文件夹");
            Files.deleteIfExists(cacheCopyPath);
            Files.deleteIfExists(SCENARIO_CACHE_PATH_PARENT);
        } catch (Exception ignored) {
        }
    }


    public static List<OpenScenarioInfo> getCacheInfoList() {
        return new ArrayList<>(scenarioInfoCache.values());
    }

    public static String getStartUpCache(String scenarioEditId) {
        OpenScenarioInfo openScenarioInfo = getCacheInfoAndValidate(scenarioEditId);
        return openScenarioInfo.getStartUpFile();
    }

    public static boolean isOpen(Long scenarioId) {
        for (OpenScenarioInfo value : scenarioInfoCache.values()) {
            if (value.getScenarioId().equals(scenarioId)) {
                return true;
            }
        }
        return false;
    }

    public static Long getScenarioId(String scenarioEditId) {
        OpenScenarioInfo openScenarioInfo = getCacheInfoAndValidate(scenarioEditId);
        return openScenarioInfo.getScenarioId();
    }

    public static List<Long> getUserId(String scenarioEditId) {
        OpenScenarioInfo openScenarioInfo = getCacheInfoAndValidate(scenarioEditId);
        return new ArrayList<>(openScenarioInfo.getUserIds().keySet());
    }

    public static int getNativeId(String scenarioEditId) {
        OpenScenarioInfo openScenarioInfo = getCacheInfoAndValidate(scenarioEditId);
        return openScenarioInfo.getNativeId();
    }

    public static String getScenarioName(String scenarioEditId) {
        OpenScenarioInfo openScenarioInfo = getCacheInfoAndValidate(scenarioEditId);
        return openScenarioInfo.getScenarioName();
    }

    public static OpenScenarioInfo getCacheInfo(String scenarioEditId) {
        return scenarioInfoCache.get(scenarioEditId);
    }

    public static OpenScenarioInfo getCacheInfoAndValidate(String scenarioEditId) {
        OpenScenarioInfo openScenarioInfo = scenarioInfoCache.get(scenarioEditId);
        if (Objects.isNull(openScenarioInfo)) {
            log.error("想定缓存不存在,想定编辑ID:{}", scenarioEditId);
            throw new ServiceException("缓存不存在，请刷新页面");
        }
        return openScenarioInfo;
    }

    public static String genScenarioRemoteBranchName(Long scenarioId, Long versionId) {
        return "Scenario-" + scenarioId + "-" + versionId;
    }

    /**
     * 获取指定想定的缓存
     *
     * @param scenarioId
     * @return
     */
    public static ScenarioEditCache getCacheByScenarioId(Long scenarioId, String startupFile) {
        ScenarioEditCacheMapper bean = SpringUtil.getBean(ScenarioEditCacheMapper.class);
        LambdaQueryWrapper<ScenarioEditCache> query = Wrappers.<ScenarioEditCache>lambdaQuery()
                .eq(ScenarioEditCache::getScenarioId, scenarioId)
                .eq(ScenarioEditCache::getStartFileName, startupFile);
        return bean.selectOne(query);
    }

    /**
     * 放入缓存
     *
     * @param scenarioEditId
     * @param scenarioId
     * @param scenarioName
     * @param localPath
     * @param startUpFile
     * @param userId
     */
    public static void putInfoCache(String scenarioEditId, Long scenarioId, String scenarioName, String localPath, String startUpFile, List<String> libraryPaths, Long userId) {
        OpenScenarioInfo openScenarioInfo = getCacheInfo(scenarioEditId);
        if (openScenarioInfo == null) {
            openScenarioInfo = new OpenScenarioInfo();
        }

        openScenarioInfo.setScenarioId(scenarioId);
        openScenarioInfo.setLocalPath(localPath);
        openScenarioInfo.setStartUpFile(startUpFile);
        openScenarioInfo.setScenarioName(scenarioName);
        openScenarioInfo.setNativeId(counter.getAndAdd(1));
        openScenarioInfo.setLibraryPaths(libraryPaths);
        openScenarioInfo.setSavedFileMd5(genFilesMds(localPath));
        openScenarioInfo.addUser(userId);
        scenarioInfoCache.put(scenarioEditId, openScenarioInfo);

        // 将缓存记录至数据库, 存在即更新
        ScenarioEditCacheDbManager bean = SpringUtil.getBean(ScenarioEditCacheDbManager.class);
        ScenarioEditCache scenarioEditCache = new ScenarioEditCache();
        scenarioEditCache.setScenarioId(scenarioId);
        scenarioEditCache.setScenarioEditId(scenarioEditId);
        scenarioEditCache.setStartFileName(startUpFile);
        bean.save(scenarioEditCache);
    }

    @SneakyThrows
    private static String genFilesMds(String localPath) {
        try (Stream<Path> pathStream = Files.walk(Paths.get(localPath))) {
            String collect = pathStream.map(p -> {
                        File file = p.toFile();
                        return file.getAbsolutePath() + "$" + file.lastModified() + "$" + file.length();
                    }).sorted()
                    .collect(Collectors.joining());
            return SecureUtil.md5(collect);
        }
    }

    public static String resetSavedFileMd5(String scenarioEditId) {
        OpenScenarioInfo info = scenarioInfoCache.get(scenarioEditId);
        info.setSavedFileMd5(genFilesMds(info.getLocalPath()));
        return info.getSavedFileMd5();
    }


    public static boolean fileHasChange(String scenarioEditId) {
        OpenScenarioInfo info = scenarioInfoCache.get(scenarioEditId);
        String fileMd5 = info.getSavedFileMd5();
        String oldMd5 = genFilesMds(info.getLocalPath());
        return !fileMd5.equals(oldMd5);
    }

    public static String getScenarioLocalCopy(String scenarioEditId) {
        String localPath = getScenarioLocalCache(scenarioEditId);
        Path path = cacheCopyPath.resolve(UUID.randomUUID().toString(true));
        ParallelUtil.copyFile(Paths.get(localPath), path);
        return path.toString();
    }

    /**
     * 获取本地缓存
     */
    public static String getScenarioLocalCache(String scenarioEditId) {
        OpenScenarioInfo info = scenarioInfoCache.get(scenarioEditId);
        if (info != null) {
            return scenarioInfoCache.get(scenarioEditId).getLocalPath();
        }

        synchronized (lockMap.get(scenarioEditId, true, Object::new)) {
            info = scenarioInfoCache.get(scenarioEditId);
            if (info != null) {
                return info.getLocalPath();
            }
            return getReplacedPath(scenarioEditId);
        }
    }


    /**
     * 清除打开的想定缓存
     */
    public static void clear(String scenarioEditId) {
        OpenScenarioInfo info = scenarioInfoCache.remove(scenarioEditId);
        if (info != null) {
            safeCleanCache(info.getLocalPath());
            try {
                // 清除数据库的记录
                ScenarioEditCacheDbManager bean = SpringUtil.getBean(ScenarioEditCacheDbManager.class);
                bean.deleteById(info.getScenarioId());
            } catch (Exception e) {
                log.error("删除数据库想定编辑缓存数据失败", e);
            }
        }
        log.info("缓存清除成功,想定编辑ID:{}", scenarioEditId);
    }


    private static String getReplacedPath(String scenarioEditId) {
        try {
            int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
            ScenarioNativeUtil.getInstance().RemoveScenario(nativeId);
        } catch (Exception ignore) {

        }
        Long scenarioId = getScenarioId(scenarioEditId);
        List<String> libraryPaths = scenarioInfoCache.get(scenarioEditId).getLibraryPaths();
        String localPathNew = copyScenarioToWorkingDir(scenarioId, libraryPaths);
        scenarioInfoCache.computeIfPresent(scenarioEditId, (k, v) -> {
            safeCleanCache(v.getLocalPath());
            v.setLocalPath(localPathNew);
            return v;
        });
        return localPathNew;
    }

    /**
     * 删除想定缓存
     */
    public static void safeCleanCache(String path) {
        try {
            if (StringUtils.isEmpty(path)) {
                return;
            }
            FileUtil.del(FileUtil.getParent(path, 1));
            log.info("删除想定缓存：{}", path);
        } catch (Exception e) {
            log.error("删除想定缓存失败,路径:{}：{}", path, e.getMessage());
        }
    }

    /**
     * 压缩想定，忽略模型库
     */
    public static void zipScenarioIgnoreLib(String scenarioEditId, File zipFile) {
        OpenScenarioInfo info = getCacheInfo(scenarioEditId);
        String localPath = info.getLocalPath();
        File localPathFile = new File(localPath);
        List<String> libraryPaths = info.getLibraryPaths();
        ParallelUtil.zip(zipFile, StandardCharsets.UTF_8, true, f -> {
            String subPath = localPathFile.toPath().relativize(f.toPath()).toString();
            return StringUtils.isEmpty(subPath) || libraryPaths.stream().noneMatch(subPath::startsWith);
        }, localPathFile);
    }


    public static String copyScenarioToWorkingDir(Long scenarioId, List<String> libraryPaths) {
        IScenarioService scenarioService = ApplicationContext.getBean(IScenarioService.class);
        Scenario scenario = scenarioService.getById(scenarioId);
        if (Objects.isNull(scenario)) {
            throw new ServiceException("想定不存在");
        }
        String targetPath;
        if (Objects.isNull(scenario.getFileId())) {
            throw new ServiceException("想定无对应的压缩文件");
        }

        targetPath = copyScenario(scenario.getFileId());

        org.springframework.util.StopWatch stopWatch = new org.springframework.util.StopWatch();
        stopWatch.start();
        linkModelLibrary(scenarioId, targetPath, libraryPaths);
        stopWatch.stop();
        log.info("关联模型库耗时: {} ms", stopWatch.getTotalTimeMillis());
        return targetPath;
    }

    /**
     * 解压想定
     */
    private static String copyScenario(long fileId) {
        XMinioClient xMinioClient = ApplicationContext.getBean(XMinioClient.class);

        Path tmpFile;
        try {
            tmpFile = Files.createTempFile("scenario", "zip");
        } catch (IOException e) {
            log.error("临时文件创建失败", e);
            throw new ServiceException("临时文件创建失败");
        }

        // 下载想定
        org.springframework.util.StopWatch stopWatch = new org.springframework.util.StopWatch();
        stopWatch.start();
        xMinioClient.download(fileId, tmpFile.toFile());
        stopWatch.stop();
        log.info("想定下载耗时: {} ms", stopWatch.getTotalTimeMillis());

        File destDir = getScenarioCacheUuidPath();

        // 解压想定
        stopWatch.start();
        XZipUtil.unzip(tmpFile.toFile(), destDir);
        stopWatch.stop();
        log.info("想定解压耗时: {} ms", stopWatch.getTotalTimeMillis());

        String[] list = destDir.list();
        assert list != null;
        if (list.length != 1) {
            throw new ServiceException("想定文件结构错误");
        }

        return destDir.getAbsolutePath() + "/" + list[0];
    }

    /**
     * 关联模型库
     */
    private static void linkModelLibrary(long scenarioId, String targetPath, List<String> libraryPaths) {
        ScenarioLibraryLinkMapper scenarioLibraryLinkMapper = ApplicationContext.getBean(ScenarioLibraryLinkMapper.class);
        List<ScenarioLibraryLink> libraryLinkList = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        for (ScenarioLibraryLink libraryLink : libraryLinkList) {
            Long libraryId = libraryLink.getLibraryId();
            if (libraryId != null) {
                addLibraryToCacheDir(scenarioId, libraryId, libraryLink.getLibraryVersionId(),
                        libraryLink.getLibraryPath(), new File(targetPath), libraryPaths);
            }
        }
    }


    /**
     * 初始化想定模型库
     */
    private static void addLibraryToCacheDir(Long scenarioId, Long libraryId, Long versionId, String libraryPath, File projectDir, List<String> libraryPaths) {
        StopWatch watch = new StopWatch();
        watch.start();
        log.info("添加模型库到想定中，想定目录：{}", projectDir);
        IModelLibraryService libraryService = ApplicationContext.getBean(IModelLibraryService.class);
        ModelLibrary library = libraryService.getById(libraryId);
        log.info("模型库信息：{}", library);
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }
        ModelLibraryVersion libraryVersion;
        if (versionId == null) {
            libraryVersion = ModelLibraryCacheUtil.getLatestVersion(libraryId);
        } else {
            ModelLibraryVersionMapper versionMapper = ApplicationContext.getBean(ModelLibraryVersionMapper.class);
            libraryVersion = versionMapper.selectById(versionId);
            if (Objects.isNull(libraryVersion)) {
                // 如果获取不到指定versionId的版本, 就获取当前模型库最新版本即可
                libraryVersion = ModelLibraryCacheUtil.getLatestVersion(libraryId);
            }
        }
        Path fullPath = projectDir.toPath().resolve(libraryPath);

        //从仓库复制指定版本到文件夹
        ModelLibraryCacheUtil.copyToTargetByVersion(scenarioId, libraryId, libraryVersion, fullPath.toString());
        //记录仓库文件夹位置
        libraryPaths.add(libraryPath);
        watch.stop();
        log.info("添加模型库耗时到想定耗时：{} s", watch.getTotalTimeSeconds());
    }

    public static void commitLibraryToCacheDir(File projectDir, List<String> libraryPaths) {
        if (CollectionUtil.isEmpty(libraryPaths)) {
            return;
        }
        VcsService vcsService = ApplicationContext.getBean(VcsService.class);
        for (String libraryPath : libraryPaths) {
            String libraryFullPath = projectDir.toPath().resolve(libraryPath).toString();
            vcsService.pullAndPush(libraryFullPath, "保存想定");
        }
    }

    public static void removeLibraryBranch(Long scenarioId, ModelLibrary library) {
        String deleteBranchPrefix = "Scenario" + "-" + scenarioId;
        VcsService vcsService = ApplicationContext.getBean(VcsService.class);
        vcsService.deleteRemoteBranch(library.getUniqueId(), deleteBranchPrefix);
    }

    /**
     * 删除模型库链接
     */
    @SneakyThrows
    public static void delLibraryFromCache(String scenarioEditId) {
        OpenScenarioInfo info = scenarioInfoCache.get(scenarioEditId);
        String localPath = info.getLocalPath();
        List<String> list = info.getLibraryPaths();
        for (String libraryName : list) {
            Path path = Paths.get(localPath, libraryName);
            com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(path);
        }
        list.clear();
    }

    /**
     * 获取所有的模型库文件夹
     */
    public static File[] getAllLibraryDir(String scenarioEditId) {
        OpenScenarioInfo info = scenarioInfoCache.get(scenarioEditId);
        List<String> libraryPaths = info.getLibraryPaths();
        String localPath = info.getLocalPath();
        return libraryPaths.stream().map(e -> new File(localPath, e)).toArray(File[]::new);
    }

    /**
     * 重新关联模型库
     */
    public static void reLinkLibrary(String scenarioEditId) {
        OpenScenarioInfo info = scenarioInfoCache.get(scenarioEditId);
        File localCacheFile = new File(info.getLocalPath());
        delLibraryFromCache(scenarioEditId);
        ScenarioLibraryLinkMapper linkMapper = ApplicationContext.getBean(ScenarioLibraryLinkMapper.class);
        List<ScenarioLibraryLink> libraryLinkList = linkMapper.getByScenarioId(info.getScenarioId());
        for (ScenarioLibraryLink link : libraryLinkList) {
            addLibraryToCacheDir(info.getScenarioId(), link.getLibraryId(), link.getLibraryVersionId(),
                    link.getLibraryPath(), localCacheFile, info.getLibraryPaths());
        }
    }

    /**
     * 获取请求参数里带的 RandomPageId
     *
     * @return
     */
    public static String getPageId() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.nonNull(requestAttributes)) {
            return requestAttributes.getRequest().getParameter(GlobalConst.RANDOM_PAGE_ID);
        }
        return null;
    }

    /**
     * 获取想定编辑中的启动文件
     *
     * @return
     */
    public static String getScenarioEditId() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.nonNull(requestAttributes)) {
            return requestAttributes.getRequest().getParameter("scenarioEditId");
        }
        return null;
    }

    /**
     * 获取想定编辑中的启动文件
     *
     * @return
     */
    public static String getStartupFile() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.nonNull(requestAttributes)) {
            String scenarioEditId = requestAttributes.getRequest().getParameter("scenarioEditId");
            if (StringUtils.isNotBlank(scenarioEditId)) {
                return getStartUpCache(scenarioEditId);
            }
        }
        return null;
    }

    @Data
    public static class OpenScenarioInfo {
        private Long scenarioId;
        private String scenarioName;
        private String localPath;
        private String startUpFile;
        // 用户以及引用次数
        private Map<Long, Integer> userIds = new ConcurrentHashMap<>();
        private int nativeId;
        private String savedFileMd5;
        private List<String> libraryPaths;

        public void addUser(Long userId) {
            int openCount = userIds.getOrDefault(userId, 0);
            userIds.put(userId, openCount + 1);
            log.info("增加会话,想定:{},用户id:{},现有会话数:{}", scenarioId, userId, userIds.get(userId));
        }

        public void removeUser(Long userId) {
            Integer openCount = userIds.get(userId);
            if (openCount == null) {
                return;
            }
            openCount--;
            if (openCount < 1) {
                userIds.remove(userId);
            } else {
                userIds.put(userId, openCount);
            }
            log.info("删除会话,想定:{},用户id:{},现有会话数:{}", scenarioId, userId, openCount);
        }

        public void reset() {
            userIds.clear();
            log.info("清空所有想定会话,想定:{}", scenarioId);
        }

        public boolean isNothing() {
            return userIds.isEmpty();
        }
    }
}
