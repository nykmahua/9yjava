package com.vire.code.scenario.elevation.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.elevation.entity.form.ElevationFileAssociateRequest;
import com.vire.code.scenario.elevation.entity.form.ElevationFileDisassociateRequest;
import com.vire.code.scenario.elevation.entity.form.ElevationFilePageRequest;
import com.vire.code.scenario.elevation.entity.model.ElevationFile;
import com.vire.code.scenario.elevation.entity.model.ElevationScenarioRelation;
import com.vire.code.scenario.elevation.entity.vo.ElevationFileVO;
import com.vire.code.scenario.elevation.entity.vo.ElevationScenarioInfoVO;
import com.vire.code.scenario.elevation.mapper.ElevationFileMapper;
import com.vire.code.scenario.elevation.mapper.ElevationScenarioRelationMapper;
import com.vire.code.scenario.elevation.service.IElevationFileService;
import com.vire.code.scenario.elevation.utils.ProductResourceLocator;
import com.vire.code.scenario.elevation.utils.SafeZipExtractor;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.ws.ScenarioEditWs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ElevationFileServiceImpl extends ServiceImpl<ElevationFileMapper, ElevationFile>
        implements IElevationFileService {

    private static final String ZIP_SUFFIX = ".zip";
    private static final String GIS_TIF_DIRECTORY = "gisTif";

    @Resource
    private ElevationScenarioRelationMapper relationMapper;

    @Resource
    private IScenarioService scenarioService;

    @Resource
    private ProductResourceLocator resourceLocator;

    @Override
    public ElevationFileVO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }

        String fileName = normalizeFileName(file.getOriginalFilename());
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(ZIP_SUFFIX)) {
            throw new ServiceException("仅支持上传zip压缩包");
        }

        String directoryName = normalizeDirectoryName(fileName.substring(0, fileName.length() - ZIP_SUFFIX.length()));
        String storagePath = GIS_TIF_DIRECTORY + "/" + directoryName;
        if (count(Wrappers.<ElevationFile>lambdaQuery().eq(ElevationFile::getStoragePath, storagePath)) > 0) {
            throw new ServiceException("同名高程文件已存在");
        }

        Path gisTifDirectory = resourceLocator.locateGisTifDirectory();
        Path targetDirectory = resourceLocator.resolveStoragePath(storagePath);
        Path temporaryDirectory = gisTifDirectory.resolve("." + directoryName + ".upload-" + UUID.randomUUID())
                .toAbsolutePath().normalize();

        try {
            Files.createDirectories(gisTifDirectory);
            if (Files.exists(targetDirectory)) {
                throw new ServiceException("同名高程文件目录已存在");
            }

            SafeZipExtractor.extract(file.getInputStream(), temporaryDirectory);
            moveDirectory(temporaryDirectory, targetDirectory);

            ElevationFile elevationFile = new ElevationFile();
            elevationFile.setUserId(LoginUtil.currentUserId());
            elevationFile.setFileName(fileName);
            elevationFile.setDirectoryName(directoryName);
            elevationFile.setStoragePath(storagePath);

            try {
                baseMapper.insert(elevationFile);
            } catch (RuntimeException exception) {
                deleteDirectory(targetDirectory);
                throw exception;
            }

            return toVO(elevationFile);
        } catch (ServiceException exception) {
            throw exception;
        } catch (Exception exception) {
            log.error("上传高程文件失败", exception);
            throw new ServiceException("上传高程文件失败");
        } finally {
            deleteDirectoryQuietly(temporaryDirectory);
        }
    }

    @Override
    public Page<ElevationFileVO> page(ElevationFilePageRequest request) {
        Page<ElevationFileVO> queryPage = request.page();
        if (queryPage.getSize() > 100) {
            queryPage.setSize(100);
        }

        String keyword = StringUtils.trimToNull(request.getKeyword());
        Page<ElevationFileVO> result = baseMapper.selectElevationPage(queryPage, keyword);
        List<ElevationFileVO> records = result.getRecords();
        if (records.isEmpty()) {
            return result;
        }

        List<Long> fileIds = records.stream()
                .map(ElevationFileVO::getId)
                .collect(Collectors.toList());
        List<ElevationScenarioRelation> relations = relationMapper.selectList(
                Wrappers.<ElevationScenarioRelation>lambdaQuery()
                        .in(ElevationScenarioRelation::getElevationFileId, fileIds)
                        .orderByAsc(ElevationScenarioRelation::getCreatedTime)
                        .orderByAsc(ElevationScenarioRelation::getId));
        List<Long> scenarioIds = relations.stream()
                .map(ElevationScenarioRelation::getScenarioId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Scenario> scenarios = scenarioIds.isEmpty()
                ? Collections.emptyMap()
                : scenarioService.listByIds(scenarioIds).stream()
                .collect(Collectors.toMap(Scenario::getId, scenario -> scenario));
        Map<Long, List<ElevationScenarioInfoVO>> scenarioMap = new LinkedHashMap<>();
        for (ElevationScenarioRelation relation : relations) {
            Scenario scenario = scenarios.get(relation.getScenarioId());
            if (scenario == null) {
                continue;
            }
            ElevationScenarioInfoVO scenarioInfo = new ElevationScenarioInfoVO();
            scenarioInfo.setScenarioId(relation.getScenarioId());
            scenarioInfo.setScenarioName(scenario.getScenarioName());
            scenarioMap.computeIfAbsent(relation.getElevationFileId(), key -> new ArrayList<>())
                    .add(scenarioInfo);
        }

        records.forEach(item -> {
            item.setFilePath(resourceLocator.toClientPath(
                    resourceLocator.resolveStoragePath(item.getStoragePath())));
            List<ElevationScenarioInfoVO> associatedScenarios = scenarioMap.getOrDefault(
                    item.getId(), Collections.emptyList());
            item.setScenarios(associatedScenarios);
            ElevationScenarioInfoVO currentScenario = associatedScenarios.stream()
                    .filter(scenario -> request.getScenarioId().equals(scenario.getScenarioId()))
                    .findFirst()
                    .orElse(null);
            item.setAssociated(currentScenario == null ? 0 : 1);
            if (currentScenario != null) {
                item.setScenarioId(currentScenario.getScenarioId());
                item.setScenarioName(currentScenario.getScenarioName());
            }
        });
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void associate(ElevationFileAssociateRequest request) {
        ElevationFile elevationFile = requireElevationFile(request.getElevationFileId());
        Scenario scenario = scenarioService.getById(request.getScenarioId());
        if (scenario == null || Integer.valueOf(1).equals(scenario.getIsDelete())) {
            throw new ServiceException("关联场景不存在");
        }

        validateOpenedScenario(request.getScenarioEditId(), request.getScenarioId());

        ElevationScenarioRelation relationByScenario = relationMapper.selectOne(
                Wrappers.<ElevationScenarioRelation>lambdaQuery()
                        .eq(ElevationScenarioRelation::getScenarioId, request.getScenarioId()));
        if (relationByScenario == null) {
            ElevationScenarioRelation relation = new ElevationScenarioRelation();
            relation.setElevationFileId(elevationFile.getId());
            relation.setScenarioId(request.getScenarioId());
            relationMapper.insert(relation);
        } else if (!elevationFile.getId().equals(relationByScenario.getElevationFileId())) {
            relationByScenario.setElevationFileId(elevationFile.getId());
            relationMapper.updateById(relationByScenario);
        }

        Path elevationDirectory = resourceLocator.resolveStoragePath(elevationFile.getStoragePath());
        if (!Files.isDirectory(elevationDirectory)) {
            throw new ServiceException("高程文件目录不存在，请重新上传");
        }

        scenarioService.setTerrainPath(request.getScenarioEditId(), resourceLocator.toClientPath(elevationDirectory));
        broadcastStartupFileUpdate(request.getScenarioEditId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void disassociate(Long id, ElevationFileDisassociateRequest request) {
        ElevationFile elevationFile = requireElevationFile(id);
        Scenario scenario = scenarioService.getById(request.getScenarioId());
        if (scenario == null || Integer.valueOf(1).equals(scenario.getIsDelete())) {
            throw new ServiceException("解绑场景不存在");
        }
        validateOpenedScenario(request.getScenarioEditId(), request.getScenarioId());

        ElevationScenarioRelation relation = relationMapper.selectOne(
                Wrappers.<ElevationScenarioRelation>lambdaQuery()
                        .eq(ElevationScenarioRelation::getElevationFileId, id)
                        .eq(ElevationScenarioRelation::getScenarioId, request.getScenarioId()));
        if (relation == null) {
            throw new ServiceException("高程文件未关联当前场景");
        }

        String expectedPath = resourceLocator.toClientPath(
                resourceLocator.resolveStoragePath(elevationFile.getStoragePath()));
        boolean scriptCleared = false;
        try {
            scenarioService.clearTerrainPath(request.getScenarioEditId(), expectedPath);
            scriptCleared = true;
            broadcastStartupFileUpdate(request.getScenarioEditId());
            if (relationMapper.deleteById(relation.getId()) == 0) {
                throw new ServiceException("解除高程文件关联失败");
            }
        } catch (RuntimeException exception) {
            if (scriptCleared) {
                try {
                    scenarioService.setTerrainPath(request.getScenarioEditId(), expectedPath);
                    broadcastStartupFileUpdate(request.getScenarioEditId());
                } catch (RuntimeException restoreException) {
                    log.error("解绑高程文件失败后恢复场景脚本失败", restoreException);
                }
            }
            throw exception;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long id) {
        ElevationFile elevationFile = requireElevationFile(id);
        long relationCount = relationMapper.selectCount(
                Wrappers.<ElevationScenarioRelation>lambdaQuery()
                        .eq(ElevationScenarioRelation::getElevationFileId, id));
        if (relationCount > 0) {
            throw new ServiceException("该高程文件仍被场景使用，请先解除所有场景关联");
        }

        Path elevationDirectory = resourceLocator.resolveStoragePath(elevationFile.getStoragePath());
        Path stagedDirectory = stageDirectoryForDeletion(elevationDirectory);
        try {
            if (baseMapper.deleteById(id) == 0) {
                throw new ServiceException("删除高程文件失败");
            }
            deleteDirectory(stagedDirectory);
        } catch (RuntimeException exception) {
            restoreStagedDirectory(stagedDirectory, elevationDirectory);
            throw exception;
        }
    }

    private ElevationFile requireElevationFile(Long id) {
        ElevationFile elevationFile = baseMapper.selectById(id);
        if (elevationFile == null) {
            throw new ServiceException("高程文件不存在");
        }
        return elevationFile;
    }

    private void validateOpenedScenario(String scenarioEditId, Long scenarioId) {
        Long openedScenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        if (!scenarioId.equals(openedScenarioId)) {
            throw new ServiceException("scenarioEditId与所选场景不匹配");
        }
    }

    private void broadcastStartupFileUpdate(String scenarioEditId) {
        String startupFile = ScenarioCacheUtil.getStartUpCache(scenarioEditId);
        ScenarioEditWs.broadcastEvent(ScenarioEditWs.Event.of(
                ScenarioEditWs.EventType.FILE_UPDATE,
                JsonObjectUtil.toJsonString(Collections.singleton(startupFile))));
    }

    private ElevationFileVO toVO(ElevationFile elevationFile) {
        ElevationFileVO vo = new ElevationFileVO();
        vo.setId(elevationFile.getId());
        vo.setFileName(elevationFile.getFileName());
        vo.setStoragePath(elevationFile.getStoragePath());
        vo.setFilePath(resourceLocator.toClientPath(
                resourceLocator.resolveStoragePath(elevationFile.getStoragePath())));
        vo.setAssociated(0);
        vo.setScenarios(new ArrayList<>());
        vo.setCreatedTime(elevationFile.getCreatedTime());
        return vo;
    }

    private static String normalizeFileName(String originalFileName) {
        if (StringUtils.isBlank(originalFileName)) {
            throw new ServiceException("上传文件名称不能为空");
        }
        String normalized = originalFileName.replace('\\', '/');
        int separatorIndex = normalized.lastIndexOf('/');
        String fileName = normalized.substring(separatorIndex + 1).trim();
        if (fileName.length() > 500) {
            throw new ServiceException("上传文件名称不能超过500个字符");
        }
        return fileName;
    }

    private static String normalizeDirectoryName(String directoryName) {
        String normalized = directoryName.trim().replaceAll("[<>:\"/\\\\|?*\\p{Cntrl}]", "_");
        normalized = normalized.replaceAll("[. ]+$", "");
        if (normalized.isEmpty() || ".".equals(normalized) || "..".equals(normalized)) {
            throw new ServiceException("压缩包文件名称不合法");
        }
        if (normalized.length() > 200) {
            throw new ServiceException("压缩包文件名称过长");
        }
        return normalized;
    }

    private static Path stageDirectoryForDeletion(Path directory) {
        if (!Files.exists(directory)) {
            return null;
        }
        Path stagedDirectory = directory.resolveSibling(
                "." + directory.getFileName() + ".delete-" + UUID.randomUUID());
        try {
            moveDirectory(directory, stagedDirectory);
            return stagedDirectory;
        } catch (IOException exception) {
            throw new ServiceException("高程文件目录正在使用，无法删除");
        }
    }

    private static void restoreStagedDirectory(Path stagedDirectory, Path originalDirectory) {
        if (stagedDirectory == null || !Files.exists(stagedDirectory) || Files.exists(originalDirectory)) {
            return;
        }
        try {
            moveDirectory(stagedDirectory, originalDirectory);
        } catch (IOException exception) {
            log.error("恢复高程文件暂存目录失败，暂存目录：{}", stagedDirectory, exception);
        }
    }

    private static void moveDirectory(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(source, target);
        }
    }

    private static void deleteDirectory(Path directory) {
        if (directory == null || !Files.exists(directory)) {
            return;
        }
        try {
            Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exception) throws IOException {
                    if (exception != null) {
                        throw exception;
                    }
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException exception) {
            throw new ServiceException("删除高程文件目录失败");
        }
    }

    private static void deleteDirectoryQuietly(Path directory) {
        try {
            deleteDirectory(directory);
        } catch (RuntimeException ignored) {
            // 临时目录清理失败不覆盖原始业务异常。
        }
    }
}
