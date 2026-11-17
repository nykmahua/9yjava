package com.vire.code.evaluate.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.feign.entity.form.EvaluationReplayImportRequest;
import com.vire.code.base.feign.entity.model.ReplayRecord;
import com.vire.code.base.feign.entity.model.WorkoutLog;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.UserDataAccessUtil;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.evaluate.entity.archive.TrainingEvaluationArchive;
import com.vire.code.evaluate.entity.form.IndicatorSystemDataSetConfigSaveForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskExportRequest;
import com.vire.code.evaluate.entity.model.EvaluationDataInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassification;
import com.vire.code.evaluate.entity.model.IndicatorSystemDataSetConfig;
import com.vire.code.evaluate.entity.model.IndicatorSystemTask;
import com.vire.code.evaluate.entity.vo.DataItemInfoVo;
import com.vire.code.evaluate.entity.vo.IndicatorClassExportVo;
import com.vire.code.evaluate.service.IEvaluationDataInfoService;
import com.vire.code.evaluate.service.IIndicatorSystemClassificationService;
import com.vire.code.evaluate.service.IIndicatorSystemDataSetConfigService;
import com.vire.code.evaluate.service.IIndicatorSystemNodeService;
import com.vire.code.evaluate.service.IIndicatorSystemService;
import com.vire.code.evaluate.service.IIndicatorSystemTaskService;
import com.vire.code.evaluate.service.ITrainingEvaluationArchiveService;
import com.vire.code.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Service
public class TrainingEvaluationArchiveServiceImpl implements ITrainingEvaluationArchiveService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TrainingEvaluationArchiveServiceImpl.class);

    private static final String MANIFEST_ENTRY = "manifest.json";
    private static final String REPLAY_BUCKET = "replay-file";
    private static final int MAX_ZIP_ENTRIES = 100000;
    private static final long MAX_ENTRY_SIZE = 20L * 1024L * 1024L * 1024L;
    private static final long MAX_TOTAL_SIZE = 100L * 1024L * 1024L * 1024L;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Autowired
    private IIndicatorSystemTaskService taskService;

    @Autowired
    private IIndicatorSystemService indicatorSystemService;

    @Autowired
    private IIndicatorSystemClassificationService classificationService;

    @Autowired
    private IIndicatorSystemDataSetConfigService configService;

    @Autowired
    private IEvaluationDataInfoService evaluationDataInfoService;

    @Autowired
    private IIndicatorSystemNodeService nodeService;

    @Autowired
    private ScenarioFeignClient scenarioFeignClient;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void exportArchive(IndicatorSystemTaskExportRequest request, HttpServletResponse response) {
        TrainingEvaluationArchive archive = buildArchive(request.getIdList());
        String fileName = "训练评估_" + LocalDateTime.now().format(TIME_FORMATTER) + ".zip";
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        CommonUtil.setHeaderFileName(response, fileName);

        Map<Long, String> sourceFileNames = collectReplayFileNames(archive.getReplayRecords());
        try (ZipOutputStream zipOutput = new ZipOutputStream(
                new BufferedOutputStream(response.getOutputStream()))) {
            for (Map.Entry<Long, String> sourceFile : sourceFileNames.entrySet()) {
                writeReplayFile(zipOutput, archive, sourceFile.getKey(), sourceFile.getValue());
            }
            writeZipEntry(zipOutput, MANIFEST_ENTRY, objectMapper.writeValueAsBytes(archive));
            zipOutput.finish();
        } catch (Exception e) {
            LOGGER.error("训练评估导出失败", e);
            throw new ServiceException("训练评估导出失败: " + safeMessage(e));
        }
    }

    private TrainingEvaluationArchive buildArchive(List<Long> requestedIds) {
        List<Long> taskIds = requestedIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (taskIds.isEmpty()) {
            throw new ServiceException("请选择需要导出的评估记录");
        }

        Map<Long, IndicatorSystemTask> taskMap = taskService.listByIds(taskIds).stream()
                .collect(Collectors.toMap(IndicatorSystemTask::getId, task -> task));
        if (taskMap.size() != taskIds.size()) {
            throw new ServiceException("部分训练评估记录不存在，请刷新列表后重试");
        }
        List<IndicatorSystemTask> tasks = taskIds.stream().map(taskMap::get).collect(Collectors.toList());
        tasks.forEach(task -> UserDataAccessUtil.requireOwner(task.getUserId(), "评估任务"));
        boolean missingReference = tasks.stream().anyMatch(task -> task.getSystemId() == null
                || task.getRecordId() == null || task.getInfoId() == null);
        if (missingReference) {
            throw new ServiceException("部分训练评估记录缺少模板、回放记录或数据配置");
        }

        List<Long> replayIds = tasks.stream().map(IndicatorSystemTask::getRecordId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<ReplayRecord> replayRecords = ResultHandleUtil.handle(
                () -> scenarioFeignClient.getReplayRecordByIds(replayIds), "获取训练评估回放记录失败");
        replayRecords = replayRecords == null ? Collections.emptyList() : replayRecords;
        Map<Long, ReplayRecord> replayMap = replayRecords.stream()
                .collect(Collectors.toMap(ReplayRecord::getId, replay -> replay, (left, right) -> left));
        if (replayMap.size() != replayIds.size()) {
            throw new ServiceException("部分训练评估关联的回放记录不存在");
        }

        List<String> uniqueIds = replayRecords.stream().map(ReplayRecord::getUniqueId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<WorkoutLog> workoutLogs = uniqueIds.isEmpty() ? Collections.emptyList() : ResultHandleUtil.handle(
                () -> scenarioFeignClient.getWorkoutLogByUniqueIds(uniqueIds), "获取训练记录失败");
        Map<String, WorkoutLog> workoutMap = workoutLogs == null ? Collections.emptyMap() : workoutLogs.stream()
                .filter(log -> log.getUniqueId() != null)
                .collect(Collectors.toMap(WorkoutLog::getUniqueId, log -> log, (left, right) -> left));

        TrainingEvaluationArchive archive = new TrainingEvaluationArchive();
        archive.setExportedAt(LocalDateTime.now().toString());
        Set<Integer> exportedSystemIds = new HashSet<>();
        Set<Long> exportedReplayIds = new HashSet<>();
        for (IndicatorSystemTask task : tasks) {
            validateTaskDependencies(task, replayMap);
            TrainingEvaluationArchive.TaskResource taskResource = new TrainingEvaluationArchive.TaskResource();
            taskResource.setTask(task);
            taskResource.setItemMapping(buildItemMapping(task));
            archive.getTasks().add(taskResource);

            if (exportedSystemIds.add(task.getSystemId())) {
                archive.getIndicatorSystems().add(buildIndicatorSystemResource(task.getSystemId()));
            }
            if (exportedReplayIds.add(task.getRecordId())) {
                ReplayRecord replay = replayMap.get(task.getRecordId());
                TrainingEvaluationArchive.ReplayResource replayResource = new TrainingEvaluationArchive.ReplayResource();
                replayResource.setSourceId(replay.getId());
                replayResource.setReplayRecord(replay);
                replayResource.setWorkoutLog(workoutMap.get(replay.getUniqueId()));
                archive.getReplayRecords().add(replayResource);
            }
        }
        return archive;
    }

    private void validateTaskDependencies(IndicatorSystemTask task, Map<Long, ReplayRecord> replayMap) {
        if (task.getSystemId() == null || indicatorSystemService.getById(task.getSystemId()) == null) {
            throw new ServiceException("评估记录[" + task.getName() + "]缺少评估模板");
        }
        ReplayRecord replay = replayMap.get(task.getRecordId());
        if (replay == null || replay.getFileList() == null) {
            throw new ServiceException("评估记录[" + task.getName() + "]缺少回放文件");
        }
        Map<Long, String> fileNames = collectReplayFileNames(Collections.singletonList(toReplayResource(replay)));
        boolean hasCsv = fileNames.values().stream().anyMatch(name -> name.toLowerCase().endsWith(".csv"));
        if (!hasCsv) {
            throw new ServiceException("评估记录[" + task.getName() + "]缺少可执行评估所需的CSV原始数据");
        }
    }

    private TrainingEvaluationArchive.ReplayResource toReplayResource(ReplayRecord replay) {
        TrainingEvaluationArchive.ReplayResource resource = new TrainingEvaluationArchive.ReplayResource();
        resource.setReplayRecord(replay);
        return resource;
    }

    private Map<String, String> buildItemMapping(IndicatorSystemTask task) {
        IndicatorSystemDataSetConfig config = configService.getById(task.getInfoId());
        if (config == null || config.getDataSetId() == null) {
            throw new ServiceException("评估记录[" + task.getName() + "]缺少数据配置");
        }
        Map<Integer, String> itemNameMap = nodeService.getSystemDataItems(task.getSystemId()).stream()
                .collect(Collectors.toMap(DataItemInfoVo::getId, DataItemInfoVo::getName, (left, right) -> left));
        Map<String, String> mapping = new LinkedHashMap<>();
        for (EvaluationDataInfo dataInfo : evaluationDataInfoService.selectListByDataSetId(config.getDataSetId())) {
            if (dataInfo.getDataItemId() != null && itemNameMap.containsKey(dataInfo.getDataItemId())) {
                mapping.put(dataInfo.getName(), itemNameMap.get(dataInfo.getDataItemId()));
            }
        }
        if (mapping.isEmpty()) {
            throw new ServiceException("评估记录[" + task.getName() + "]缺少CSV字段映射");
        }
        return mapping;
    }

    private TrainingEvaluationArchive.IndicatorSystemResource buildIndicatorSystemResource(Integer systemId) {
        IndicatorSystem system = indicatorSystemService.getById(systemId);
        IndicatorSystemClassification classification = classificationService.getById(system.getClassificationId());
        TrainingEvaluationArchive.IndicatorSystemResource resource =
                new TrainingEvaluationArchive.IndicatorSystemResource();
        resource.setSourceId(systemId);
        resource.setClassificationName(classification == null ? "训练评估" : classification.getName());
        resource.setIndicatorSystem(indicatorSystemService.exportIndicatorSystemData(systemId));
        return resource;
    }

    private Map<Long, String> collectReplayFileNames(
            List<TrainingEvaluationArchive.ReplayResource> replayResources) {
        Map<Long, String> files = new LinkedHashMap<>();
        try {
            for (TrainingEvaluationArchive.ReplayResource replayResource : replayResources) {
                ReplayRecord replay = replayResource.getReplayRecord();
                if (replay == null || replay.getFileList() == null) {
                    continue;
                }
                collectFileNodes(objectMapper.readTree(replay.getFileList()), files);
            }
        } catch (IOException e) {
            throw new ServiceException("回放文件清单解析失败");
        }
        return files;
    }

    private void collectFileNodes(JsonNode node, Map<Long, String> files) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            node.forEach(child -> collectFileNodes(child, files));
            return;
        }
        if (!node.isObject()) {
            return;
        }
        JsonNode fileIdNode = node.get("fileId");
        if (fileIdNode != null && fileIdNode.canConvertToLong()) {
            JsonNode fileNameNode = node.get("fileName");
            String fileName = fileNameNode == null ? "file-" + fileIdNode.asLong() : fileNameNode.asText();
            files.putIfAbsent(fileIdNode.asLong(), fileName);
        }
        node.fields().forEachRemaining(field -> collectFileNodes(field.getValue(), files));
    }

    private void writeReplayFile(ZipOutputStream output, TrainingEvaluationArchive archive,
                                 Long sourceId, String originalName) throws Exception {
        String entryName = "files/" + sourceId + "/" + safeEntryFileName(originalName);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        long size;
        output.putNextEntry(new ZipEntry(entryName));
        try (InputStream input = new DigestInputStream(
                new BufferedInputStream(minioFeignClient.downloadFile(sourceId)), digest)) {
            size = copy(input, output, MAX_ENTRY_SIZE);
        } finally {
            output.closeEntry();
        }

        TrainingEvaluationArchive.FileResource fileResource = new TrainingEvaluationArchive.FileResource();
        fileResource.setSourceId(sourceId);
        fileResource.setEntryName(entryName);
        fileResource.setOriginalName(normalizeOriginalName(originalName));
        fileResource.setSize(size);
        fileResource.setSha256(toHex(digest.digest()));
        archive.getFiles().add(fileResource);
    }

    private void writeZipEntry(ZipOutputStream output, String entryName, byte[] bytes) throws IOException {
        output.putNextEntry(new ZipEntry(entryName));
        output.write(bytes);
        output.closeEntry();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> importArchive(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请选择需要导入的训练评估ZIP文件");
        }

        Path tempDir = null;
        List<Long> uploadedFileIds = new ArrayList<>();
        List<Long> importedReplayIds = new ArrayList<>();
        try {
            tempDir = Files.createTempDirectory("training-evaluation-import-");
            extractArchive(file, tempDir);
            TrainingEvaluationArchive archive = readAndValidateManifest(tempDir);
            Map<Long, Long> fileIdMap = uploadArchiveFiles(archive, tempDir, uploadedFileIds);
            Map<Long, Long> replayIdMap = importReplayResources(archive, fileIdMap, importedReplayIds);
            Map<Integer, Integer> systemIdMap = importIndicatorSystems(archive);
            return importTasks(archive, replayIdMap, systemIdMap);
        } catch (ServiceException e) {
            cleanupRemoteResources(importedReplayIds, uploadedFileIds);
            throw e;
        } catch (Exception e) {
            cleanupRemoteResources(importedReplayIds, uploadedFileIds);
            LOGGER.error("训练评估导入失败", e);
            throw new ServiceException("训练评估导入失败: " + safeMessage(e));
        } finally {
            deleteTempDirectory(tempDir);
        }
    }

    private void extractArchive(MultipartFile file, Path tempDir) throws IOException {
        int entryCount = 0;
        long totalSize = 0L;
        Set<String> entryNames = new HashSet<>();
        try (ZipInputStream zipInput = new ZipInputStream(new BufferedInputStream(file.getInputStream()))) {
            ZipEntry entry;
            while ((entry = zipInput.getNextEntry()) != null) {
                if (++entryCount > MAX_ZIP_ENTRIES) {
                    throw new ServiceException("导入包文件数量超过限制");
                }
                String entryName = entry.getName();
                if (entryName == null || !entryNames.add(entryName)) {
                    throw new ServiceException("导入包包含空名称或重复文件");
                }
                Path target = resolveSafeEntry(tempDir, entryName);
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                    continue;
                }
                Files.createDirectories(target.getParent());
                long entrySize = 0L;
                try (OutputStream output = new BufferedOutputStream(Files.newOutputStream(target,
                        StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE))) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = zipInput.read(buffer)) != -1) {
                        entrySize += read;
                        totalSize += read;
                        if (entrySize > MAX_ENTRY_SIZE || totalSize > MAX_TOTAL_SIZE) {
                            throw new ServiceException("导入包解压后大小超过限制");
                        }
                        output.write(buffer, 0, read);
                    }
                }
                zipInput.closeEntry();
            }
        }
        if (entryCount == 0) {
            throw new ServiceException("导入包为空或不是有效的ZIP文件");
        }
    }

    private TrainingEvaluationArchive readAndValidateManifest(Path tempDir) throws Exception {
        Path manifestPath = resolveSafeEntry(tempDir, MANIFEST_ENTRY);
        if (!Files.isRegularFile(manifestPath)) {
            throw new ServiceException("导入包缺少manifest.json");
        }
        TrainingEvaluationArchive archive;
        try (InputStream input = Files.newInputStream(manifestPath)) {
            archive = objectMapper.readValue(input, TrainingEvaluationArchive.class);
        }
        if (!TrainingEvaluationArchive.FORMAT_VERSION.equals(archive.getFormatVersion())) {
            throw new ServiceException("不支持的训练评估导入包版本: " + archive.getFormatVersion());
        }
        if (CollectionUtil.isEmpty(archive.getTasks())
                || CollectionUtil.isEmpty(archive.getIndicatorSystems())
                || CollectionUtil.isEmpty(archive.getReplayRecords())
                || CollectionUtil.isEmpty(archive.getFiles())) {
            throw new ServiceException("导入包缺少训练评估任务或依赖资源");
        }

        Set<Long> fileIds = new HashSet<>();
        for (TrainingEvaluationArchive.FileResource resource : archive.getFiles()) {
            if (resource.getSourceId() == null || !fileIds.add(resource.getSourceId())) {
                throw new ServiceException("导入包文件索引无效或重复");
            }
            Path path = resolveSafeEntry(tempDir, resource.getEntryName());
            if (!Files.isRegularFile(path)) {
                throw new ServiceException("导入包缺少文件: " + resource.getOriginalName());
            }
            long size = Files.size(path);
            if (!Objects.equals(size, resource.getSize())) {
                throw new ServiceException("导入包文件大小校验失败: " + resource.getOriginalName());
            }
            if (resource.getSha256() == null || !sha256(path).equalsIgnoreCase(resource.getSha256())) {
                throw new ServiceException("导入包文件校验失败: " + resource.getOriginalName());
            }
            normalizeOriginalName(resource.getOriginalName());
        }

        validateResourceReferences(archive);
        return archive;
    }

    private void validateResourceReferences(TrainingEvaluationArchive archive) {
        Set<Integer> systemIds = new HashSet<>();
        for (TrainingEvaluationArchive.IndicatorSystemResource resource : archive.getIndicatorSystems()) {
            if (resource.getSourceId() == null || resource.getIndicatorSystem() == null
                    || !systemIds.add(resource.getSourceId())) {
                throw new ServiceException("导入包的指标体系索引无效或重复");
            }
        }
        Set<Long> replayIds = new HashSet<>();
        for (TrainingEvaluationArchive.ReplayResource resource : archive.getReplayRecords()) {
            if (resource.getSourceId() == null || resource.getReplayRecord() == null
                    || !replayIds.add(resource.getSourceId())) {
                throw new ServiceException("导入包的回放记录索引无效或重复");
            }
        }
        for (TrainingEvaluationArchive.TaskResource resource : archive.getTasks()) {
            IndicatorSystemTask task = resource.getTask();
            if (task == null || !systemIds.contains(task.getSystemId()) || !replayIds.contains(task.getRecordId())) {
                throw new ServiceException("导入包中的评估任务依赖关系不完整");
            }
            if (resource.getItemMapping() == null || resource.getItemMapping().isEmpty()) {
                throw new ServiceException("导入包中的评估任务缺少CSV字段映射");
            }
        }
    }

    private Map<Long, Long> uploadArchiveFiles(TrainingEvaluationArchive archive, Path tempDir,
                                                List<Long> uploadedFileIds) throws Exception {
        Map<Long, Long> fileIdMap = new HashMap<>();
        for (TrainingEvaluationArchive.FileResource resource : archive.getFiles()) {
            Path path = resolveSafeEntry(tempDir, resource.getEntryName());
            try (InputStream input = new BufferedInputStream(Files.newInputStream(path))) {
                MinioFileCommonVo uploaded = ResultHandleUtil.handle(
                        () -> minioFeignClient.addFileWithFileName(REPLAY_BUCKET,
                                resource.getOriginalName(), input),
                        "上传训练评估回放文件失败");
                if (uploaded == null || uploaded.getId() == null) {
                    throw new ServiceException("上传训练评估回放文件失败: 返回文件ID为空");
                }
                fileIdMap.put(resource.getSourceId(), uploaded.getId());
                uploadedFileIds.add(uploaded.getId());
            }
        }
        return fileIdMap;
    }

    private Map<Long, Long> importReplayResources(TrainingEvaluationArchive archive,
                                                   Map<Long, Long> fileIdMap,
                                                   List<Long> importedReplayIds) throws Exception {
        Map<Long, Long> replayIdMap = new HashMap<>();
        for (TrainingEvaluationArchive.ReplayResource resource : archive.getReplayRecords()) {
            ReplayRecord replayRecord = resource.getReplayRecord();
            if (replayRecord == null || replayRecord.getFileList() == null) {
                throw new ServiceException("导入包中的回放记录不完整");
            }
            JsonNode fileList = objectMapper.readTree(replayRecord.getFileList());
            replaceFileIds(fileList, fileIdMap);
            replayRecord.setFileList(objectMapper.writeValueAsString(fileList));

            EvaluationReplayImportRequest request = new EvaluationReplayImportRequest();
            request.setReplayRecord(replayRecord);
            request.setWorkoutLog(resource.getWorkoutLog());
            Long replayId = ResultHandleUtil.handle(
                    () -> scenarioFeignClient.importEvaluationReplay(request),
                    "恢复训练评估回放记录失败");
            if (replayId == null) {
                throw new ServiceException("恢复训练评估回放记录失败: 返回记录ID为空");
            }
            replayIdMap.put(resource.getSourceId(), replayId);
            importedReplayIds.add(replayId);
        }
        return replayIdMap;
    }

    private void replaceFileIds(JsonNode node, Map<Long, Long> fileIdMap) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            node.forEach(child -> replaceFileIds(child, fileIdMap));
            return;
        }
        if (!node.isObject()) {
            return;
        }
        ObjectNode objectNode = (ObjectNode) node;
        JsonNode fileIdNode = objectNode.get("fileId");
        if (fileIdNode != null && fileIdNode.canConvertToLong()) {
            Long newFileId = fileIdMap.get(fileIdNode.asLong());
            if (newFileId == null) {
                throw new ServiceException("导入包缺少回放文件ID: " + fileIdNode.asLong());
            }
            objectNode.put("fileId", newFileId);
        }
        objectNode.fields().forEachRemaining(field -> replaceFileIds(field.getValue(), fileIdMap));
    }

    private Map<Integer, Integer> importIndicatorSystems(TrainingEvaluationArchive archive) {
        Map<Integer, Integer> systemIdMap = new HashMap<>();
        String suffix = "_训练评估导入_" + LocalDateTime.now().format(TIME_FORMATTER);
        int index = 1;
        for (TrainingEvaluationArchive.IndicatorSystemResource resource : archive.getIndicatorSystems()) {
            IndicatorClassExportVo classExport = new IndicatorClassExportVo();
            classExport.setClassName(resource.getClassificationName() + suffix + "_" + index++);
            classExport.setSystemVoList(Collections.singletonList(resource.getIndicatorSystem()));
            List<Integer> importedIds = indicatorSystemService.importIndicatorSystem(classExport);
            if (importedIds.size() != 1) {
                throw new ServiceException("恢复评估模板失败");
            }
            systemIdMap.put(resource.getSourceId(), importedIds.get(0));
        }
        return systemIdMap;
    }

    private List<Long> importTasks(TrainingEvaluationArchive archive, Map<Long, Long> replayIdMap,
                                   Map<Integer, Integer> systemIdMap) {
        List<Long> importedTaskIds = new ArrayList<>();
        for (TrainingEvaluationArchive.TaskResource resource : archive.getTasks()) {
            IndicatorSystemTask sourceTask = resource.getTask();
            Integer newSystemId = systemIdMap.get(sourceTask.getSystemId());
            Long newReplayId = replayIdMap.get(sourceTask.getRecordId());
            Long csvFileId = ResultHandleUtil.handle(
                    () -> scenarioFeignClient.getEvaDataFileId(newReplayId),
                    "获取导入后的评估CSV文件失败");
            if (csvFileId == null) {
                throw new ServiceException("导入后的回放记录缺少评估CSV文件");
            }

            Map<String, Integer> itemMap = rebuildItemMapping(newSystemId, resource.getItemMapping());
            String taskName = resolveImportedTaskName(sourceTask.getName());
            IndicatorSystemDataSetConfigSaveForm saveForm = new IndicatorSystemDataSetConfigSaveForm();
            saveForm.setImportFlag(1);
            saveForm.setFileId(csvFileId);
            saveForm.setIndicatorSystemId(newSystemId);
            saveForm.setDataSource(1);
            saveForm.setConfigType(0);
            saveForm.setTaskName(taskName);
            saveForm.setItemMap(JSONObject.toJSONString(itemMap));
            Integer configId = configService.saveConfig(saveForm);

            IndicatorSystemTask importedTask = new IndicatorSystemTask();
            importedTask.setName(taskName);
            importedTask.setCreateTime(LocalDateTime.now());
            importedTask.setSystemId(newSystemId);
            importedTask.setRecordId(newReplayId);
            importedTask.setState(0);
            importedTask.setScore(null);
            importedTask.setUserId(LoginUtil.currentUserId());
            importedTask.setInfoId(configId);
            taskService.save(importedTask);
            importedTaskIds.add(importedTask.getId());
        }
        return importedTaskIds;
    }

    private Map<String, Integer> rebuildItemMapping(Integer systemId, Map<String, String> sourceMapping) {
        Map<String, Integer> dataItemIdByName = nodeService.getSystemDataItems(systemId).stream()
                .collect(Collectors.toMap(DataItemInfoVo::getName, DataItemInfoVo::getId, (left, right) -> left));
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> mapping : sourceMapping.entrySet()) {
            Integer dataItemId = dataItemIdByName.get(mapping.getValue());
            if (dataItemId == null) {
                throw new ServiceException("导入的评估模板缺少元数据: " + mapping.getValue());
            }
            result.put(mapping.getKey(), dataItemId);
        }
        return result;
    }

    private String resolveImportedTaskName(String sourceName) {
        String baseName = sourceName == null || sourceName.trim().isEmpty() ? "训练评估" : sourceName.trim();
        if (taskService.count(new QueryWrapper<IndicatorSystemTask>().lambda()
                .eq(IndicatorSystemTask::getName, baseName)) == 0) {
            return baseName;
        }
        for (int i = 1; i <= 10000; i++) {
            String candidate = baseName + "_导入" + i;
            if (taskService.count(new QueryWrapper<IndicatorSystemTask>().lambda()
                    .eq(IndicatorSystemTask::getName, candidate)) == 0) {
                return candidate;
            }
        }
        throw new ServiceException("无法生成不重复的训练评估名称");
    }

    private void cleanupRemoteResources(List<Long> replayIds, List<Long> fileIds) {
        for (Long replayId : replayIds) {
            try {
                scenarioFeignClient.deleteEvaluationReplay(replayId);
            } catch (Exception e) {
                LOGGER.error("清理导入失败的回放记录失败, replayId:{}", replayId, e);
            }
        }
        for (Long fileId : fileIds) {
            try {
                minioFeignClient.delete(fileId);
            } catch (Exception e) {
                LOGGER.error("清理导入失败的回放文件失败, fileId:{}", fileId, e);
            }
        }
    }

    private Path resolveSafeEntry(Path root, String entryName) {
        if (entryName == null || entryName.trim().isEmpty()) {
            throw new ServiceException("导入包包含非法文件路径");
        }
        Path normalizedRoot = root.toAbsolutePath().normalize();
        Path target = normalizedRoot.resolve(entryName).normalize();
        if (!target.startsWith(normalizedRoot)) {
            throw new ServiceException("导入包包含越界文件路径");
        }
        return target;
    }

    private String normalizeOriginalName(String originalName) {
        if (originalName == null || originalName.trim().isEmpty()) {
            throw new ServiceException("回放文件名称不能为空");
        }
        String normalized = originalName.replace('\\', '/');
        if (normalized.startsWith("/") || normalized.matches("^[A-Za-z]:.*")) {
            throw new ServiceException("回放文件名称包含绝对路径");
        }
        for (String segment : normalized.split("/")) {
            if ("..".equals(segment)) {
                throw new ServiceException("回放文件名称包含越界路径");
            }
        }
        return normalized;
    }

    private String safeEntryFileName(String originalName) {
        String normalized = normalizeOriginalName(originalName);
        String fileName = normalized.substring(normalized.lastIndexOf('/') + 1)
                .replaceAll("[^A-Za-z0-9._-]", "_");
        return fileName.isEmpty() ? "replay-file" : fileName;
    }

    private long copy(InputStream input, OutputStream output, long limit) throws IOException {
        byte[] buffer = new byte[8192];
        long total = 0L;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > limit) {
                throw new ServiceException("单个回放文件超过导出限制");
            }
            output.write(buffer, 0, read);
        }
        return total;
    }

    private String sha256(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = new DigestInputStream(
                new BufferedInputStream(Files.newInputStream(path)), digest)) {
            byte[] buffer = new byte[8192];
            while (input.read(buffer) != -1) {
                // DigestInputStream updates the digest while reading.
            }
        }
        return toHex(digest.digest());
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            builder.append(String.format("%02x", value & 0xff));
        }
        return builder.toString();
    }

    private void deleteTempDirectory(Path tempDir) {
        if (tempDir == null || !Files.exists(tempDir)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(tempDir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    LOGGER.warn("删除训练评估导入临时文件失败: {}", path, e);
                }
            });
        } catch (IOException e) {
            LOGGER.warn("清理训练评估导入临时目录失败: {}", tempDir, e);
        }
    }

    private String safeMessage(Exception e) {
        return e.getMessage() == null ? "未知错误" : e.getMessage();
    }
}
