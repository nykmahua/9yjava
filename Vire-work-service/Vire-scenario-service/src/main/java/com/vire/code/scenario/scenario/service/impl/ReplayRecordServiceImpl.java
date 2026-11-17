package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aspose.words.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.entity.form.TaskVo;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.feign.EvaluateFeignClient;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.feign.entity.form.MultiOriginDataSetImportRequest;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.timelog.TimeLog;
import com.vire.code.base.utils.*;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.scenario.config.FileConfig;
import com.vire.code.scenario.module.entity.vo.KillChain;
import com.vire.code.scenario.module.entity.vo.KillChainList;
import com.vire.code.scenario.module.entity.vo.ReplayFileInfo;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.reviewer.utils.DetectStrikeDataDeserializer;
import com.vire.code.scenario.reviewer.utils.csv.CsvDeserializer;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.convert.IReplayRecordConvert;
import com.vire.code.scenario.scenario.entity.dto.*;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.*;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.enums.AERConvertType;
import com.vire.code.scenario.scenario.enums.FileTypeEnum;
import com.vire.code.scenario.scenario.enums.ReplayRecordStateEnum;
import com.vire.code.scenario.scenario.event.OperationDataCsvChangedEvent;
import com.vire.code.scenario.scenario.mapper.ReplayRecordMapper;
import com.vire.code.scenario.scenario.service.*;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentSimpleSetProvider;
import com.vire.code.scenario.scenario.utils.GraphvizProUtil;
import com.vire.code.scenario.scenario.utils.PageableCsvReader;
import com.vire.code.scenario.scenario.utils.UuidUtil;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkComm;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkData;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkTypology;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.StringUtils;
import feign.Response;
import lombok.Data;
import lombok.SneakyThrows;
import org.apache.catalina.connector.ClientAbortException;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.poi.util.BoundedInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:16
 */
@Service
public class ReplayRecordServiceImpl extends ServiceImpl<ReplayRecordMapper, ReplayRecord> implements IReplayRecordService {

    private static final Logger log = LoggerFactory.getLogger(ReplayRecordServiceImpl.class);

    private static final String OPERATION_DATA_CSV_PREFIX = "ZRAutoFlightCMDEvent_";

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private IReplayRecordConvert replayRecordConvert;

    @Autowired
    private IScenarioService scenarioService;
    @Autowired
    private IGroupService groupService;

    @Autowired
    private IRecycleService recycleService;

    @Autowired
    @Lazy
    private IReplayRecordGroupService replayRecordGroupService;

    @Autowired
    private FileConfig fileConfig;

    @Autowired
    private ExperimentDesignProvider designProvider;

    @Autowired
    private TaskFeignClient taskFeignClient;

    @Autowired
    private ExperimentSimpleSetProvider simpleSetProvider;

    @Autowired
    private EvaluateFeignClient evaluateFeignClient;

    @Autowired
    private XMinioClient xMinioClient;

    @Autowired
    private IAerAnalysisScriptService aerAnalysisScriptService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public List<String> checkCanAdd(ReplayRecordCheckReq req) {
        List<String> replayName = req.getFileNames()
                .stream()
                .map(PicUtil::getNameWithoutSuffix)
                .collect(Collectors.toList());
        LambdaQueryWrapper<ReplayRecord> queryWrapper = new LambdaQueryWrapper<ReplayRecord>();
        queryWrapper.in(ReplayRecord::getName, replayName)
                .eq(ReplayRecord::getType, Constants.REPLAY_FILE_OTHER)
                .eq(ReplayRecord::getIsCommon, CommonConstants.TRUE)
                .eq(ReplayRecord::getGroupId, req.getGroupId())
                .eq(ReplayRecord::getIsDelete, CommonConstants.FALSE);
        List<ReplayRecord> list = list(queryWrapper);
        List<String> containReplayNames = list.stream()
                .map(ReplayRecord::getName)
                .collect(Collectors.toList());
        return req.getFileNames().stream()
                .filter(name -> containReplayNames.contains(PicUtil.getNameWithoutSuffix(name)))
                .collect(Collectors.toList());
    }

    /**
     * 创建公共的回放记录
     *
     * @param req
     * @param userId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addReplayFileManual(ReplayRecordAddReq req, Long userId) {
        req.setUserId(null);
        Map<String, ReplayFileInfoDto> fileMap = addReplayFileInternal(req);
        saveReplayFile(req, fileMap, userId, Constants.REPLAY_FILE_OTHER, true);
    }

    @Override
    public void addReplayFileManualWithInputStream(ReplayRecordAddReq req,
                                                   InputStream inputStream, Long userId) {
        req.setUserId(null);
        Map<String, ReplayFileInfoDto> fileMap = addReplayFileWithInputStream(req, inputStream);
        saveReplayFile(req, fileMap, userId, Constants.REPLAY_FILE_OTHER, true);
    }

    /**
     * 自动处理重复
     *
     * @param req
     * @param userId
     */
    @Override
    public Long addReplayFileForScenario(ReplayRecordAddReq req, Long userId) {
        Map<String, ReplayFileInfoDto> fileMap = Collections.emptyMap();
        if (fileConfig.isLocalModel()) {
            fileMap = dealFileStorageByLocalLMode(req);
        } else if (req.getOutputLocalPath() != null) {
        } else {
            if (CollectionUtil.isEmpty(req.getFile())) {
                throw new ServiceException("文件不能为空");
            }
            fileMap = addReplayFileInternal(req);
        }
        return saveReplayFile(req, fileMap, userId, ObjectUtil.isNotNull(req.getType()) ? req.getType() : Constants.REPLAY_FILE_SCENARIO, false);
    }

    private Map<String, ReplayFileInfoDto> dealFileStorageByLocalLMode(ReplayRecordAddReq req) {
        String localOutputDir = req.getLocalOutputDir();
        if (StringUtils.isBlank(localOutputDir) || !FileUtil.exist(localOutputDir)) {
            throw new ServiceException("本地模式处理回放文件, 请求参数中目录为空");
        }
        Map<String, ReplayFileInfoDto> fileMap = new ConcurrentHashMap<>();
        List<File> fileList = FileUtil.loopFiles(localOutputDir);
        ExecutorService executorService = Executors.newFixedThreadPool(5);
        List<List<File>> split = ListUtil.split(fileList, 10);
        CountDownLatch countDownLatch = new CountDownLatch(split.size());
        String replayRecordSaveDir = LocalCacheUtil.genModelCommonCacheRandomPath("ReplayRecordSave");
        File emptyFile = new File(replayRecordSaveDir, "tmp.txt");
        FileUtil.appendUtf8String("", emptyFile);
        List<Future<Boolean>> futures = new ArrayList<Future<Boolean>>();
        for (List<File> tmpFileList : split) {
            Future<Boolean> future = executorService.submit(() -> {
                try {
                    for (File tmpFile : tmpFileList) {
                        String originalFilename = Paths.get(localOutputDir).relativize(tmpFile.toPath()).toString();
                        String suffix = PicUtil.isValidReplayFileName(originalFilename);
                        String message = "调用文件服务上传文件失败";
                        MinioFileCommonVo resultData = ResultHandleUtil.handle(
                                () -> minioFeignClient.addFileWithFileName(Constants.REPLAY_FILE_BUCKET, originalFilename, FileUtil.getInputStream(emptyFile)),
                                message);
                        if (Objects.isNull(resultData)) {
                            log.error(message + ", 返回数据为空");
                            throw new ServiceException(message + ", 返回数据为空");
                        }
                        String fullPath = resultData.getFullPath();
                        Long fileId = resultData.getId();

                        // 进行记录
                        ReplayFileInfoDto tmp = fileMap.computeIfAbsent(suffix, (key) -> {
                            ReplayFileInfoDto replayFileInfoDto = new ReplayFileInfoDto();
                            replayFileInfoDto.setFileType(suffix);
                            replayFileInfoDto.setFiles(new CopyOnWriteArrayList<>());
                            return replayFileInfoDto;
                        });
                        tmp.getFiles().add(new ReplayFileInfoDto.FileInfo(originalFilename, fileId));

                        // targetFilePath，在minio存储中的地址
                        Path targetFilePath = Paths.get(fileConfig.getDataDir(), fullPath);
                        CopyOption[] options = new CopyOption[1];
                        options[0] = StandardCopyOption.REPLACE_EXISTING;
                        FileUtil.copy(tmpFile.toPath(), targetFilePath, options);
                    }
                    return true;
                } catch (Exception e) {
                    return false;
                } finally {
                    countDownLatch.countDown();
                }
            });
            futures.add(future);
        }
        try {
            countDownLatch.await();
            for (Future<Boolean> future : futures) {
                if (!future.get()) {
                    throw new ServiceException("处理回放文件存储异常");
                }
            }
        } catch (Exception e) {
            log.error("处理回放文件存储异常", e);
            throw new ServiceException("处理回放文件存储异常");
        } finally {
            try {
                FileUtil.del(emptyFile);
            } catch (Exception ignore) {

            }
            try {
                executorService.shutdown();
            } catch (Exception ignore) {

            }
        }

        return fileMap;
    }

    /**
     * 新建一个空回放记录
     *
     * @param req
     * @param userId
     */
    @Override
    public Long emptyAddReplayRecord(ReplayRecordEmptyAddReq req, Long userId) {
        ReplayRecord replayRecord = BeanUtil.copyProperties(req, ReplayRecord.class);

        if (ObjectUtil.isNull(replayRecord.getType())) {
            replayRecord.setType(Constants.REPLAY_FILE_SCENARIO);
        }

        // 默认为私有
        replayRecord.setIsCommon(0);
        replayRecord.setCreatedBy(userId);
        replayRecord.setUpdatedBy(userId);
        // 上传中, 等完成
        replayRecord.setState(ReplayRecordStateEnum.UPLOADING.getCode());

        if (count(new LambdaQueryWrapper<ReplayRecord>()
                .eq(ReplayRecord::getUniqueId, req.getUniqueId())) > 0) {
            throw new ServiceException("已存在该回放记录，不允许再次添加");
        }

        save(replayRecord);
        return replayRecord.getId();
    }

    @SneakyThrows
    private Map<String, ReplayFileInfoDto> addReplayFileWithInputStream(ReplayRecordAddReq req, InputStream inputStream) {
        String originalFilename = req.getOriginalFilename();
        Long fileSize = req.getFileSize();

        Map<String, ReplayFileInfoDto> fileMap = new HashMap<>();
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        // 增加对zip压缩包文件的支持
        if (originalFilename.endsWith(".zip")) {
            AtomicBoolean aerFileExists = new AtomicBoolean(false);
            // 解压压缩包
            try {
                ZipArchiveInputStream zipInputStream = new ZipArchiveInputStream(inputStream);
                ZipArchiveEntry entry;
                while ((entry = zipInputStream.getNextZipEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String fileName = entry.getName();
                    if (fileName.endsWith(".aer")) {
                        aerFileExists.set(true);
                    }
                    try {
                        BoundedInputStream innerInputStream = new BoundedInputStream(zipInputStream, entry.getSize());
                        innerInputStream.setPropagateClose(false);
                        saveFileWithInputStream(fileMap, innerInputStream, entry.getSize(), fileName);
                    } catch (ServiceException se) {
                        throw se;
                    } catch (Exception e) {
                        log.error("读取zip文件失败", e);
                        throw new ServiceException("读取zip文件失败");
                    }
                }
            } catch (ServiceException se) {
                throw se;
            } catch (Exception e) {
                log.error("读取zip文件失败", e);
                throw new ServiceException("读取zip文件失败");
            }
            if (!aerFileExists.get()) {
                log.info("不存在AER文件");
            }
        } else {
            saveFileWithInputStream(fileMap, inputStream, fileSize, originalFilename);
        }
        stopWatch.stop();
        log.info("文件上传耗时:{}, {}", originalFilename, stopWatch.getTotalTimeSeconds());

        return fileMap;
    }

    @SneakyThrows
    private Long saveReplayFile(ReplayRecordAddReq req, Map<String, ReplayFileInfoDto> fileMap,
                                Long userId, Integer type, boolean isCommon) {
        String replayName = req.getName();
        String extension = FilenameUtils.getExtension(replayName);
        // 想定名称可能有点，所以只去除部分后缀
        if (StringUtils.equalsAnyIgnoreCase(extension, ".zip", ".aer")) {
            replayName = FilenameUtils.getBaseName(replayName);
        }
        ReplayRecordDto dto = new ReplayRecordDto();
        dto.setName(replayName);
        dto.setDescribed(req.getDescribed());
        dto.setFileList(new ArrayList<>(fileMap.values()));
        dto.setCreatedBy(userId);
        dto.setType(type);
        dto.setSourceId(req.getSourceId());
        dto.setIsCommon(isCommon ? 1 : 0);
        dto.setUserId(req.getUserId());
        dto.setUniqueId(req.getUniqueId());
        dto.setGroupId(req.getGroupId());
        dto.setExperimentBatchId(req.getExperimentBatchId());
        dto.setLocalOutputDir(req.getOutputLocalPath());

        Long id = addReplayFile(dto);

        if (dto.getName().contains("BatchSimulation_")) {
            updateSampleReplayRecordId(id, req.getUniqueId());
        }

        createOriginDataset(fileMap);
        return id;
    }

    // 查询任务当中的设计方案，查询到当前回访数据，更新试验样本里的data数据
    private synchronized void updateSampleReplayRecordId(long recordId, String uuid) throws JsonProcessingException {
        JsonNode taskExtra = getTaskExtra(uuid);
        int seq = -1;
        String sampleSetId = null;
        if (taskExtra != null) {
            seq = getSampleSeqFromTask(taskExtra);
            sampleSetId = getSampleSetIdFromTask(taskExtra);
        }

        ExperimentSimpleSet experimentSimpleSet = simpleSetProvider.getOne(new LambdaQueryWrapper<ExperimentSimpleSet>()
                .eq(ExperimentSimpleSet::getId, sampleSetId));
        String data = experimentSimpleSet.getData();

//        List<EnvironmentParamDTO> environmentParamDTOS = JacksonUtil.readListValue(data, EnvironmentParamDTO.class);
        JSONArray jsonArray = JSONArray.parseArray(data);
        for (int i = 0; i < jsonArray.size(); i++) {
            if (i == seq) {
                JSONObject json = (JSONObject)jsonArray.get(i);
                json.put("replayRecordId",recordId);
            }
        }


//        for (int i = 0; i < environmentParamDTOS.size(); i++) {
//            if (i == seq) {
//                EnvironmentParamDTO environmentParamDTO = environmentParamDTOS.get(i);
//                environmentParamDTO.setReplayRecordId(recordId);
//                log.info("序号:{},回放ID:{}", seq, recordId);
//                break;
//            }
//        }

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
//        String updateData = objectMapper.writeValueAsString(environmentParamDTOS);
        String updateData = JSON.toJSONString(jsonArray);
        experimentSimpleSet.setData(updateData);
        simpleSetProvider.update(experimentSimpleSet, new LambdaQueryWrapper<ExperimentSimpleSet>()
                .eq(ExperimentSimpleSet::getId, experimentSimpleSet.getId()));
    }

    private String getSampleSetIdFromTask(JsonNode taskExtraJson) {
        JsonNode sampleSetIdNode = taskExtraJson.get("sampleSetId");
        if (sampleSetIdNode == null) {
            return null;
        }
        return sampleSetIdNode.asText();
    }

    private int getSampleSeqFromTask(JsonNode taskExtraJson) {
        int sequence = -1;
        JsonNode variableFileNode = taskExtraJson.get("variableFile");
        if (variableFileNode != null) {
            String variableFile = variableFileNode.asText();
            variableFile = StringUtils.replace(variableFile, ".txt", "");
            String[] paths = StringUtils.split(variableFile, "/");
            if (paths != null && paths.length > 0) {
                String lastPath = paths[paths.length - 1];
                String[] splits = StringUtils.split(lastPath, "_");
                if (splits.length > 3) {
                    sequence = Integer.parseInt(splits[3]);
                }
            }
        }
        return sequence;
    }

    private JsonNode getTaskExtra(String uuid) throws JsonProcessingException {
        TaskVo task = ResultHandleUtil.handle(() -> taskFeignClient.getDetail(null, uuid), "获取任务失败");
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        String taskExtra = task.getExtra();
        if (taskExtra != null) {
            return mapper.readTree(taskExtra);
        }
        return null;
    }

    @SneakyThrows
    private Map<String, ReplayFileInfoDto> addReplayFileInternal(ReplayRecordAddReq req) {
        List<MultipartFile> fileList = req.getFile();
        Map<String, ReplayFileInfoDto> fileMap = new HashMap<>();
        AtomicBoolean aerFileExists = new AtomicBoolean(false);
        for (MultipartFile file : fileList) {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            String originalFilename = file.getOriginalFilename();
            if (StringUtils.isBlank(originalFilename)) {
                continue;
            }
            if (StringUtils.endsWith(originalFilename, ".aer")) {
                aerFileExists.set(true);
            }
            // 增加对zip压缩包文件的支持
            if (originalFilename.endsWith(".zip")) {
                // 解压压缩包
                try {
                    ZipArchiveInputStream zis = new ZipArchiveInputStream(file.getInputStream());
                    ZipArchiveEntry entry;
                    while ((entry = zis.getNextZipEntry()) != null) {
                        if (entry.isDirectory()) {
                            continue;
                        }
                        String fileName = entry.getName();
                        if (StringUtils.endsWith(fileName, ".aer")) {
                            aerFileExists.set(true);
                        }
                        try {
                            BoundedInputStream inputStream = new BoundedInputStream(zis, entry.getSize());
                            inputStream.setPropagateClose(false);
                            saveFileWithInputStream(fileMap, inputStream, entry.getSize(), fileName);
//                            saveFile(fileMap, inputStream, fileName);
                        } catch (ServiceException se) {
                            throw se;
                        } catch (Exception e) {
                            log.error("读取zip文件失败", e);
                            throw new ServiceException("读取zip文件失败");
                        }
                    }
                } catch (ServiceException se) {
                    throw se;
                } catch (Exception e) {
                    log.error("读取zip文件失败", e);
                    throw new ServiceException("读取zip文件失败");
                }
            } else {
                saveFileWithInputStream(fileMap, file.getInputStream(), file.getSize(), originalFilename);
//                saveFile(fileMap, file.getInputStream(), originalFilename);
            }
            stopWatch.stop();
            log.info("文件上传耗时:{}, {}", file.getOriginalFilename(), stopWatch.getTotalTimeSeconds());
        }

        if (!aerFileExists.get()) {
            log.warn("不存在AER文件");
        }

        return fileMap;
    }

    private void saveFile(Map<String, ReplayFileInfoDto> fileMap, InputStream inputStream, String
            originalFilename) {
        String suffix = PicUtil.isValidReplayFileName(originalFilename);
        String message = "调用文件服务上传文件失败";
        MinioFileCommonVo resultData = ResultHandleUtil.handle(
                () -> minioFeignClient.addFileWithFileName(Constants.REPLAY_FILE_BUCKET, originalFilename, inputStream),
                message);
        if (Objects.isNull(resultData)) {
            log.error(message + ", 返回数据为空");
            throw new ServiceException(message + ", 返回数据为空");
        }
        long fileId = resultData.getId();

        ReplayFileInfoDto tmp = fileMap.computeIfAbsent(suffix, (key) -> {
            ReplayFileInfoDto replayFileInfoDto = new ReplayFileInfoDto();
            replayFileInfoDto.setFileType(suffix);
            replayFileInfoDto.setFiles(new ArrayList<>());
            return replayFileInfoDto;
        });
        tmp.getFiles().add(new ReplayFileInfoDto.FileInfo(originalFilename, fileId));
    }

    private void saveFileWithInputStream(Map<String, ReplayFileInfoDto> fileMap,
                                         InputStream inputStream, String originalFilename) {
        String suffix = PicUtil.isValidReplayFileName(originalFilename);
        MinioFileCommonVo resultData = xMinioClient.upload(Constants.REPLAY_FILE_BUCKET, originalFilename, inputStream);
        long fileId = resultData.getId();

        ReplayFileInfoDto tmp = fileMap.computeIfAbsent(suffix, (key) -> {
            ReplayFileInfoDto replayFileInfoDto = new ReplayFileInfoDto();
            replayFileInfoDto.setFileType(suffix);
            replayFileInfoDto.setFiles(new ArrayList<>());
            return replayFileInfoDto;
        });
        tmp.getFiles().add(new ReplayFileInfoDto.FileInfo(originalFilename, fileId));
    }

    private void saveFileWithInputStream(Map<String, ReplayFileInfoDto> fileMap,
                                         InputStream inputStream, Long fileSize, String originalFilename) {
        String suffix = PicUtil.isValidReplayFileName(originalFilename);
        MinioFileCommonVo resultData = xMinioClient.upload(Constants.REPLAY_FILE_BUCKET, originalFilename, fileSize, inputStream);
        long fileId = resultData.getId();

        ReplayFileInfoDto tmp = fileMap.computeIfAbsent(suffix, (key) -> {
            ReplayFileInfoDto replayFileInfoDto = new ReplayFileInfoDto();
            replayFileInfoDto.setFileType(suffix);
            replayFileInfoDto.setFiles(new ArrayList<>());
            return replayFileInfoDto;
        });
        tmp.getFiles().add(new ReplayFileInfoDto.FileInfo(originalFilename, fileId));
    }

    @Override
    public Long addReplayFile(ReplayRecordDto replayRecordDto) {
        ReplayRecord replayRecord = replayRecordConvert.toEntity(replayRecordDto);
        // 更新人默认为创建人
        if (replayRecord.getCreatedBy() == null) {
            long createdBy = replayRecordDto.getUserId() == null ? 0L : replayRecordDto.getUserId();
            replayRecord.setCreatedBy(createdBy);
        }
        replayRecord.setUpdatedBy(replayRecord.getCreatedBy());
        replayRecord.setState(ReplayRecordStateEnum.UPLOADED.getCode());
        replayRecord.setLocalOutputDir(replayRecordDto.getLocalOutputDir());

        // 做名称校验
        LambdaQueryWrapper<ReplayRecord> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(replayRecordDto.getUniqueId())) {
            queryWrapper.eq(ReplayRecord::getUniqueId, replayRecordDto.getUniqueId());
        } else {
            Integer isCommon = replayRecordDto.getIsCommon();
            queryWrapper.eq(ReplayRecord::getName, replayRecordDto.getName())
                    .eq(ReplayRecord::getType, replayRecordDto.getType())
                    .eq(ReplayRecord::getIsCommon, isCommon)
                    .eq(ReplayRecord::getIsDelete, CommonConstants.FALSE);
            Long groupId = replayRecordDto.getGroupId();
            if (Objects.nonNull(groupId)) {
                queryWrapper.eq(ReplayRecord::getGroupId, groupId);
            }
        }
        List<ReplayRecord> list = list(queryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            // 存在则更新
            ReplayRecord replayRecordRecordInDb = list.get(0);
            replayRecord.setId(replayRecordRecordInDb.getId());

            String fileListDb = replayRecordRecordInDb.getFileList();
            List<ReplayFileInfoDto> replayFilesInDb;
            if (StringUtils.isNotBlank(fileListDb)) {
                replayFilesInDb = JSON.parseArray(fileListDb, ReplayFileInfoDto.class);
            } else {
                replayFilesInDb = new ArrayList<>();
            }
            Map<String, ReplayFileInfoDto> fileInfoMapInDb = replayFilesInDb.stream().collect(Collectors.toMap(ReplayFileInfoDto::getFileType, a -> a, (v1, v2) -> v2));

            List<ReplayFileInfoDto> fileList = replayRecordDto.getFileList();
            for (ReplayFileInfoDto infoDto : fileList) {
                // 每个infoDto的fileType都不一样
                String fileType = infoDto.getFileType();
                ReplayFileInfoDto replayFileInDb = fileInfoMapInDb.get(fileType);

                if (Objects.isNull(replayFileInDb)) {
                    // 新类型
                    ReplayFileInfoDto tmp = new ReplayFileInfoDto();
                    replayFilesInDb.add(tmp);
                    tmp.setFileType(fileType);
                    tmp.setFiles(infoDto.getFiles());
                } else {
                    if (CollectionUtil.isNotEmpty(replayFileInDb.getFiles())) {
                        // 数据库已存在该类型的文件记录
                        Map<String, ReplayFileInfoDto.FileInfo> fileMapInDb = replayFileInDb.getFiles().stream()
                                .collect(Collectors.toMap(ReplayFileInfoDto.FileInfo::getFileName, a -> a, (a1, a2) -> a2));
                        for (ReplayFileInfoDto.FileInfo fileInfo : infoDto.getFiles()) {
                            String fileName = fileInfo.getFileName();
                            if (fileMapInDb.containsKey(fileName)) {
                                // 已存在进行更新
                                ReplayFileInfoDto.FileInfo fileInfo1 = fileMapInDb.get(fileName);
                                // 删除以前的回放文件
                                ResultHandleUtil.handle(() -> minioFeignClient.delete(fileInfo1.getFileId()), "删除旧回放文件失败");
                                fileInfo1.setFileId(fileInfo.getFileId());
                            } else {
                                // 不存在，进行添加
                                replayFileInDb.getFiles().add(fileInfo);
                            }
                        }
                    } else {
                        // 旧逻辑
                        Long fileId = replayFileInDb.getFileId();
                        ResultHandleUtil.handle(() -> minioFeignClient.delete(fileId), "删除旧回放文件失败");
                        replayFileInDb.setFileId(null);
                        replayFileInDb.setFiles(infoDto.getFiles());
                    }
                }
            }
            // 重新设置回放记录的回放文件列表
            replayRecord.setFileList(JSON.toJSONString(replayFilesInDb));
            updateById(replayRecord);
        } else {
            // 不存在则新建
            replayRecord.setFileList(JSON.toJSONString(replayRecordDto.getFileList()));
            save(replayRecord);
        }
        if (containsOperationDataCsv(replayRecordDto)) {
            eventPublisher.publishEvent(new OperationDataCsvChangedEvent(replayRecord.getId()));
        }
        return replayRecord.getId();
    }

    @Override
    public ResultPage<ReplayRecordVo> search(ReplayRecordSearchForm form, Long userId) {
        form.setUserId(userId);
        if (StrUtils.isNotBlank(form.getKeyword())) {
            form.setKeyword(form.getKeyword().toLowerCase());
        }
        Page<ReplayRecord> page = this.baseMapper.searchByPage(form.page(ReplayRecord.class), form);

        ResultPage<ReplayRecordVo> data = ResultPage.fromPage(page, ReplayRecordVo.class);
        List<ReplayRecord> records = page.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return data;
        }


        Set<Long> designIds = records.parallelStream().filter(a -> StringUtils.isNotBlank(a.getExperimentBatchId())).map(a -> {
            String experimentBatchId = a.getExperimentBatchId();
            return Long.parseLong(experimentBatchId.substring(0, experimentBatchId.indexOf("#")));
        }).collect(Collectors.toSet());
        Map<Long, ExperimentDesignVo> designInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(designIds)) {
            designInfoMap.putAll(designProvider.listByIds(designIds).stream()
                    .map(a -> BeanUtil.copyProperties(a, ExperimentDesignVo.class))
                    .collect(Collectors.toMap(ExperimentDesignVo::getId, a -> a)));
        }

        // 补充groupName
        Map<Long, String> groupMap = getGroupMap(records);
        Map<Long, List<ReplayFileInfo>> replayFileInfo = getReplayFileInfo(records);

        data.setData(records.stream().map(record -> {
            Long recordId = record.getId();

            ReplayRecordVo vo = replayRecordConvert.toVo(record);
            vo.setFileList(replayFileInfo.get(recordId));
            vo.setGroupName(groupMap.get(recordId));

            String experimentBatchId = record.getExperimentBatchId();
            if (StringUtils.isNotBlank(experimentBatchId)) {
                Long designId = Long.parseLong(experimentBatchId.substring(0, experimentBatchId.indexOf("#")));
                ExperimentDesignVo experimentDesignVo = designInfoMap.get(designId);
                if (Objects.nonNull(experimentDesignVo)) {
                    vo.setExperimentName(experimentDesignVo.getName());
                }
            }
            return vo;
        }).collect(Collectors.toList()));
        return data;
    }

    private Map<Long, String> getGroupMap(List<ReplayRecord> records) {
        Set<Long> scenarioIds = records.parallelStream().map(ReplayRecord::getSourceId).collect(Collectors.toSet());

        if (CollectionUtil.isEmpty(scenarioIds)) {
            return Collections.emptyMap();
        }
        Map<Long, Long> scenarioGroupMap = scenarioService.list(new LambdaQueryWrapper<Scenario>()
                        .select(Scenario::getId, Scenario::getGroupId).in(Scenario::getId, scenarioIds))
                .stream()
                .filter(a -> Objects.nonNull(a.getGroupId()))
                .collect(Collectors.toMap(Scenario::getId, Scenario::getGroupId, (a1, a2) -> a2));

        Collection<Long> groupIds = scenarioGroupMap.values();
        if (CollectionUtil.isEmpty(groupIds)) {
            return Collections.emptyMap();
        }
        Map<Long, String> groupNameMap = groupService.list(new LambdaQueryWrapper<Group>().select(Group::getId, Group::getName)
                        .in(Group::getId, groupIds))
                .stream()
                .collect(Collectors.toMap(Group::getId, Group::getName, (a1, a2) -> a2));

        Map<Long, String> recordGroupMap = new HashMap<>();
        for (ReplayRecord record : records) {
            Long groupId = scenarioGroupMap.get(record.getSourceId());
            if (groupId == null) {
                continue;
            }
            String groupName = groupNameMap.get(groupId);
            if (StringUtils.isBlank(groupName)) {
                continue;
            }
            recordGroupMap.put(record.getId(), groupName);
        }

        return recordGroupMap;
    }

    private Map<Long, List<ReplayFileInfo>> getReplayFileInfo(List<ReplayRecord> records) {
        Map<Long, List<ReplayFileInfo>> map = new HashMap<>();
        Map<Long, List<ReplayFileInfo>> replayFilesFromDb = getReplayFilesFromDb(records);
        map.putAll(replayFilesFromDb);

        Map<Long, List<ReplayFileInfo>> replayFilesFromLocal = getReplayFilesFromLocal(records);
        map.putAll(replayFilesFromLocal);
        return map;
    }

    private Map<Long, List<ReplayFileInfo>> getReplayFilesFromDb(List<ReplayRecord> records) {
        // FILE_ID <-> RECORD_ID
        Map<Long, Long> fileIdMap = new HashMap<>();

        Set<Long> fileIds = new HashSet<>();
        for (ReplayRecord record : records) {
            Long recordId = record.getId();
            Set<Long> mFileIds = getReplayFileIds(record);
            if (mFileIds == null || mFileIds.isEmpty()) {
                continue;
            }
            for (Long fileId : mFileIds) {
                fileIdMap.put(fileId, recordId);
                fileIds.add(fileId);
            }
        }

        if (fileIds.isEmpty()) {
            return Collections.emptyMap();
        }

        MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
        fileInfoGetRequest.setIds(new ArrayList<>(fileIds));

        List<MinioFileCommonVo> infos = ResultHandleUtil.
                handle(() -> minioFeignClient.infos2(fileInfoGetRequest),
                        "获取文件信息失败");

        Map<Long, List<ReplayFileInfo>> fileInfoMap = new HashMap<>();
        for (MinioFileCommonVo info : infos) {
            Long id = info.getId();
            Long recordId = fileIdMap.get(id);
            ReplayFileInfo fileInfo = new ReplayFileInfo(info.getOriginalName(), info.getSize());
            fileInfoMap.computeIfAbsent(recordId, k -> new ArrayList<>()).add(fileInfo);
        }

        return fileInfoMap;
    }

    private Map<Long, List<ReplayFileInfo>> getReplayFilesFromLocal(List<ReplayRecord> records) {
        Map<Long, List<ReplayFileInfo>> fileInfoMap = new HashMap<>();
        if (CollectionUtil.isEmpty(records)) {
            return fileInfoMap;
        }

        for (ReplayRecord record : records) {
            List<ReplayFileInfo> fileInfoList = new ArrayList<>();
            String localOutputDir = record.getLocalOutputDir();
            if (StringUtils.isEmpty(localOutputDir)) {
                continue;
            }
            File localOutputDirFile = new File(localOutputDir);
            if (!localOutputDirFile.exists()) {
                continue;
            }
            Collection<File> files = FileUtils.listFiles(localOutputDirFile, null, false);
            for (File file : files) {
                ReplayFileInfo fileInfo = new ReplayFileInfo(file.getName(), file.length());
                fileInfoList.add(fileInfo);
            }
            fileInfoMap.put(record.getId(), fileInfoList);
        }

        return fileInfoMap;
    }


    private Set<Long> getReplayFileIds(ReplayRecord record) {
        String fileList = record.getFileList();
        if (StringUtils.isBlank(fileList)) {
            return null;
        }

        List<ReplayFileInfoDto> replayFiles = null;
        try {
            replayFiles = JSON.parseArray(record.getFileList(), ReplayFileInfoDto.class);
        } catch (Exception e) {
            log.info("文件结构反序列化失败:{}", e.getMessage());
        }
        if (CollectionUtils.isEmpty(replayFiles)) {
            return null;
        }

        Set<Long> fileIds = new HashSet<>();
        for (ReplayFileInfoDto replayFile : replayFiles) {
            List<ReplayFileInfoDto.FileInfo> files = replayFile.getFiles();
            for (ReplayFileInfoDto.FileInfo file : files) {
                Long fileId = file.getFileId();
                if (fileId != null) {
                    fileIds.add(fileId);
                }
            }
        }

        return fileIds;
    }


    /**
     * 查询满足包含回放文件的想定/案列数据
     *
     * @param form
     * @return
     */
    @Override
    public ResultPage<ReplayRecordSourceInfoVo> searchSource(ReplayRecordSourceSearchForm form) {
        Page<ReplayRecordSourceDto> page = form.page(ReplayRecordSourceDto.class);
        Page<ReplayRecordSourceDto> result = baseMapper.searchSourceByPage(page);
        ResultPage<ReplayRecordSourceInfoVo> returnData = ResultPage.fromPage(result, ReplayRecordSourceInfoVo.class);
        if (CollectionUtil.isEmpty(result.getRecords())) {
            return returnData;
        }
        returnData.setData(result.getRecords().stream().map(replayRecordConvert::toVo).collect(Collectors.toList()));
        return returnData;
    }

    /**
     * 逻辑删除
     *
     * @param form
     * @param userId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAll(ReplayRecordDeleteForm form, Long userId) {
        Long sourceId = form.getSourceId();
        Long groupId = form.getGroupId();
        ReplayRecord update = new ReplayRecord();
        update.setIsDelete(CommonConstants.TRUE);
        update.setUpdatedBy(userId);
        LambdaQueryWrapper<ReplayRecord> updateWrapper = new LambdaQueryWrapper<>();
        if (Objects.isNull(groupId)) {
            if (Objects.isNull(sourceId)) {
                // 删除公共回放文件
                updateWrapper.eq(ReplayRecord::getIsCommon, 1).isNull(ReplayRecord::getUserId);
            } else {
                // 删除指定sourceId的回放记录
                updateWrapper.eq(ReplayRecord::getIsCommon, 0)
                        .eq(ReplayRecord::getUserId, userId).eq(ReplayRecord::getSourceId, sourceId);
            }
        } else {
            updateWrapper.eq(ReplayRecord::getIsCommon, 1).eq(ReplayRecord::getGroupId, groupId);
        }

        List<Long> waitToDeleteIds = list(updateWrapper).stream().map(ReplayRecord::getId)
                .collect(Collectors.toList());
        update(update, updateWrapper);

        // 添加进回收站
        List<RecycleAddForm> forms = waitToDeleteIds.stream().map(id -> {
            RecycleAddForm formInner = new RecycleAddForm();
            formInner.setSourceId(id);
            formInner.setType(RecycleEnum.REPLAY_FILE_LOG.getCode());
            return formInner;
        }).collect(Collectors.toList());
        recycleService.addBatch(forms);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByScenarioIds(List<Long> scenarioIds, Long userId) {
        if (CollectionUtil.isEmpty(scenarioIds)) {
            return;
        }

        LambdaQueryWrapper<ReplayRecord> queryWrapper = new LambdaQueryWrapper<ReplayRecord>()
                .in(ReplayRecord::getSourceId, scenarioIds)
                .eq(ReplayRecord::getIsDelete, CommonConstants.FALSE);
        List<Long> replayRecordIds = list(queryWrapper).stream()
                .map(ReplayRecord::getId)
                .collect(Collectors.toList());
        if (CollectionUtil.isEmpty(replayRecordIds)) {
            return;
        }

        ResultHandleUtil.handle(
                () -> evaluateFeignClient.deleteIndicatorSystemTaskByRecordIds(replayRecordIds),
                "删除想定关联评估任务失败");

        ReplayRecord update = new ReplayRecord();
        update.setIsDelete(CommonConstants.TRUE);
        update.setUpdatedBy(userId);
        update(update, new LambdaQueryWrapper<ReplayRecord>()
                .in(ReplayRecord::getId, replayRecordIds));

        List<RecycleAddForm> forms = replayRecordIds.stream().map(id -> {
            RecycleAddForm form = new RecycleAddForm();
            form.setSourceId(id);
            form.setType(RecycleEnum.REPLAY_FILE_LOG.getCode());
            return form;
        }).collect(Collectors.toList());
        recycleService.addBatch(forms);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long replayFileId, Long userId) {
        ReplayRecord update = new ReplayRecord();
        update.setId(replayFileId);
        update.setIsDelete(CommonConstants.TRUE);
        update.setUpdatedBy(userId);
        updateById(update);

        // 添加进回收站
        RecycleAddForm formInner = new RecycleAddForm();
        formInner.setSourceId(replayFileId);
        formInner.setType(RecycleEnum.REPLAY_FILE_LOG.getCode());
        recycleService.add(formInner);
    }

    @TimeLog
    @Override
    public void download(Long id, HttpServletResponse response) throws IOException {
        ReplayRecord record = getById(id);
        if (Objects.isNull(record) || Objects.equals(record.getIsDelete(), CommonConstants.TRUE)) {
            throw new ServiceException("未找到指定回放记录");
        }

        Long sourceId = record.getSourceId();
        Scenario scenario = scenarioService.getById(sourceId);
        String name;
        if (Objects.isNull(scenario)) {
            name = record.getName() + ".zip";
        } else {
            name = scenario.getScenarioName() + "_回放文件.zip";
        }

        ServletOutputStream output = response.getOutputStream();
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name, "UTF-8"));
        response.setContentType("application/zip");
        response.setHeader("Transfer-Encoding", "chunked");

        String localOutputDir = record.getLocalOutputDir();
        if (localOutputDir == null || localOutputDir.isEmpty()) {
            downloadFromMinIO(record, name, output);
        } else {
            downloadFromLocal(record, output);
        }
    }

    private void downloadFromLocal(ReplayRecord record, OutputStream output) {
        String localOutputDir = record.getLocalOutputDir();
        File zipFile = new File(localOutputDir);
        if (!zipFile.exists()) {
            log.error("压缩目录{}不存在", localOutputDir);
            throw new ServiceException("目录不存在");
        }
        try {
            ZipUtil.zip(zipFile, output);
        } catch (IOException e) {
            if (e instanceof ClientAbortException) {
                log.info("文件[{}]下载取消", localOutputDir);
            } else {
                log.error("文件[{}]压缩失败", localOutputDir, e);
            }
        }
    }

    private void downloadFromMinIO(ReplayRecord replayLog, String name, OutputStream output) {
        List<ReplayFileInfoDto> fileList = JSON.parseArray(replayLog.getFileList(), ReplayFileInfoDto.class);
        if (CollectionUtil.isEmpty(fileList)) {
            throw new ServiceException("回放记录无可下载的文件");
        }

        Set<Long> fileIds = new HashSet<>();
        fileList.forEach(it -> {
            List<ReplayFileInfoDto.FileInfo> files = it.getFiles();
            if (files == null || files.isEmpty()) {
                return;
            }
            for (ReplayFileInfoDto.FileInfo file : files) {
                Long fileId = file.getFileId();
                if (fileId != null) {
                    fileIds.add(file.getFileId());
                }
            }
        });

        String fileIdStr = StringUtils.join(fileIds, ",");
        try (Response resp = minioFeignClient.downloadBatch(fileIdStr, name)) {
            IOUtils.copy(resp.body().asInputStream(), output);
        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new ServiceException("文件下载失败");
        }
    }

    @Override
    public void downloadReplayFile(Long id, String fileName, HttpServletResponse response) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("未找到对应回放记录");
        }

        String localOutputDir = replayRecord.getLocalOutputDir();
        if (StringUtils.isNotBlank(localOutputDir)) {
            Path path = Paths.get(localOutputDir, fileName);
            File file = path.toFile();
            if (!file.exists()) {
                log.error("文件{}不存在", fileName);
                throw new ServiceException("文件" + fileName + "不存在");
            }
            try (InputStream inputStream = Files.newInputStream(path)) {
                OutputStream os = response.getOutputStream();
                response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
                IOUtils.copy(inputStream, os);
                os.flush();
            } catch (IOException e) {
                if (e instanceof ClientAbortException) {
                    log.info("文件[{}]下载取消", fileName);
                } else {
                    log.error("文件[{}]下载失败", fileName, e);
                    throw new ServiceException("文件下载失败");
                }
            }
        } else {
            List<ReplayFileInfoDto> replayFileInfoDtos = JSON.parseArray(replayRecord.getFileList(), ReplayFileInfoDto.class);
            if (CollectionUtil.isEmpty(replayFileInfoDtos)) {
                throw new ServiceException("未找到对应类型的文件");
            }
            String fileType = PicUtil.isValidReplayFileName(fileName);

            // 类型过滤
            ReplayFileInfoDto fileGroup = replayFileInfoDtos.stream()
                    .filter(replayFile -> fileType.equals(replayFile.getFileType())).findAny().orElse(null);
            if (fileGroup == null) {
                throw new ServiceException("未找到对应类型的文件");
            }

            // 文件名称过滤
            ReplayFileInfoDto.FileInfo fileInfo = fileGroup.getFiles().stream()
                    .filter(file -> fileName.equals(file.getFileName()))
                    .findAny().orElse(null);
            if (fileInfo == null) {
                throw new ServiceException("未找到对应类型的文件");
            }

            try (InputStream inputStream = minioFeignClient.downloadFile(fileInfo.getFileId())) {
                OutputStream os = response.getOutputStream();
                response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
                IOUtils.copy(inputStream, os);
                os.flush();
            } catch (IOException e) {
                if (e instanceof ClientAbortException) {
                    log.info("文件[{}]下载取消", fileName);
                } else {
                    log.error("文件[{}]下载失败", fileName, e);
                    throw new ServiceException("文件下载失败");
                }
            }
        }
    }


    @Override
    public void downloadReplayFiles(Long id, String fileIds, HttpServletResponse response) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord) || Objects.equals(replayRecord.getIsDelete(), CommonConstants.TRUE)) {
            throw new ServiceException("未找到指定回放记录");
        }
        String[] split = fileIds.split(",");
        if (split.length == 0) {
            throw new ServiceException("文件ID为空");
        }
        List<Long> fileList = Arrays.stream(split).map(Long::parseLong).collect(Collectors.toList());
        Map<Long, String> fileOriginalNameMap = new HashMap<>();

        MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
        fileInfoGetRequest.setIds(fileList);

        JsonNode resultJsonNode = ResultHandleUtil.handle(
                () -> minioFeignClient.infos(fileInfoGetRequest), "获取文件信息失败"
        );
        ArrayNode array = (ArrayNode) resultJsonNode;
        if (!array.isEmpty()) {
            for (JsonNode fileCommonNode : array) {
                long fileId = fileCommonNode.get("id").asLong();
                fileOriginalNameMap.put(fileId, fileCommonNode.get("originalName").asText());
            }
        }

        Long sourceId = replayRecord.getSourceId();
        Scenario scenario = scenarioService.getById(sourceId);
        String name;
        if (Objects.isNull(scenario)) {
            name = replayRecord.getName() + ".zip";
        } else {
            name = scenario.getScenarioName() + "_回放文件.zip";
        }

        try {
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name, "UTF-8"));
            OutputStream outputStream = response.getOutputStream();
            ZipUtil.serialFileToZip(outputStream, fileList, fileId -> {
                List<ZipUtil.FileInfo> fileInfos = new ArrayList<>();
                try {
                    InputStream inputStream = minioFeignClient.downloadFile(fileId);
                    fileInfos.add(new ZipUtil.FileInfo(inputStream, fileOriginalNameMap.get(fileId)));
                } catch (Exception e) {
                    log.error(String.format("获取文件异常, fileId:%s", fileId), e);
                    throw new ServiceException("获取文件异常");
                }
                return fileInfos;
            });
        } catch (Exception e) {
            throw new ServiceException("获取输出流异常");
        }
    }

    @Override
    public InputStream downloadEvtFile(long id) {
        ReplayFileInfoDto evtFileInfo = getReplayFileInfoDto(id);
        Long fileId = evtFileInfo.getFiles().get(0).getFileId();
        return minioFeignClient.downloadFile(fileId);
    }

    @Override
    public InputStream downloadEvtFile(long id, String evtName) {
        ReplayFileInfoDto evtFileInfo = getReplayFileInfoDto(id);

        Long fileId = evtFileInfo.getFiles().get(0).getFileId();
        if (StrUtils.isNotBlank(evtName)) {
            List<ReplayFileInfoDto.FileInfo> files = evtFileInfo.getFiles();
            List<ReplayFileInfoDto.FileInfo> fileInfos = CollUtils.filterToList(files, item -> item.getFileName().equals(evtName));
            if (CollUtils.isEmpty(fileInfos)) {
                throw new ServiceException("未找到该回放文件");
            }
            fileId = fileInfos.get(0).getFileId();
        }
        return minioFeignClient.downloadFile(fileId);
    }

    @Override
    public InputStream downloadOperationDataCsv(long id) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("回放记录不存在");
        }

        String localOutputDir = replayRecord.getLocalOutputDir();
        if (StringUtils.isNotBlank(localOutputDir)) {
            return downloadOperationDataCsvFromLocal(localOutputDir);
        }
        return downloadOperationDataCsvFromMinio(replayRecord.getFileList());
    }

    private InputStream downloadOperationDataCsvFromLocal(String localOutputDir) {
        File outputDir = new File(localOutputDir);
        if (!outputDir.isDirectory()) {
            throw new ServiceException("回放输出目录不存在");
        }

        File[] csvFiles = outputDir.listFiles(file -> file.isFile() && isOperationDataCsv(file.getName()));
        if (csvFiles == null || csvFiles.length == 0) {
            throw new ServiceException("未找到指令操作数据CSV文件");
        }

        File csvFile = Arrays.stream(csvFiles)
                .max(Comparator.comparingLong(File::lastModified))
                .orElseThrow(() -> new ServiceException("未找到指令操作数据CSV文件"));
        try {
            return Files.newInputStream(csvFile.toPath());
        } catch (IOException e) {
            log.error("读取指令操作数据CSV文件失败, file:{}", csvFile.getAbsolutePath(), e);
            throw new ServiceException("读取指令操作数据CSV文件失败");
        }
    }

    private InputStream downloadOperationDataCsvFromMinio(String fileListJson) {
        if (StringUtils.isBlank(fileListJson)) {
            throw new ServiceException("未找到指令操作数据CSV文件");
        }

        List<ReplayFileInfoDto> replayFiles = JSON.parseArray(fileListJson, ReplayFileInfoDto.class);
        if (CollectionUtil.isEmpty(replayFiles)) {
            throw new ServiceException("未找到指令操作数据CSV文件");
        }
        ReplayFileInfoDto.FileInfo csvFile = replayFiles.stream()
                .filter(Objects::nonNull)
                .map(ReplayFileInfoDto::getFiles)
                .filter(CollectionUtil::isNotEmpty)
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .filter(file -> isOperationDataCsv(file.getFileName()))
                .filter(file -> file.getFileId() != null)
                .max(Comparator.comparing(ReplayFileInfoDto.FileInfo::getFileName))
                .orElseThrow(() -> new ServiceException("未找到指令操作数据CSV文件"));
        return minioFeignClient.downloadFile(csvFile.getFileId());
    }

    private boolean isOperationDataCsv(String fileName) {
        String name = FilenameUtils.getName(fileName);
        if (StringUtils.isBlank(name)) {
            return false;
        }
        String lowerCaseName = name.toLowerCase(Locale.ROOT);
        return lowerCaseName.startsWith(OPERATION_DATA_CSV_PREFIX.toLowerCase(Locale.ROOT))
                && lowerCaseName.endsWith(".csv");
    }

    private boolean containsOperationDataCsv(ReplayRecordDto replayRecordDto) {
        if (CollectionUtil.isNotEmpty(replayRecordDto.getFileList())) {
            boolean contains = replayRecordDto.getFileList().stream()
                    .filter(Objects::nonNull)
                    .map(ReplayFileInfoDto::getFiles)
                    .filter(CollectionUtil::isNotEmpty)
                    .flatMap(Collection::stream)
                    .filter(Objects::nonNull)
                    .map(ReplayFileInfoDto.FileInfo::getFileName)
                    .anyMatch(this::isOperationDataCsv);
            if (contains) {
                return true;
            }
        }
        if (StringUtils.isBlank(replayRecordDto.getLocalOutputDir())) {
            return false;
        }
        File outputDir = new File(replayRecordDto.getLocalOutputDir());
        File[] csvFiles = outputDir.listFiles(file -> file.isFile() && isOperationDataCsv(file.getName()));
        return csvFiles != null && csvFiles.length > 0;
    }

    private ReplayFileInfoDto getReplayFileInfoDto(long id) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("回放记录不存在");
        }

        List<ReplayFileInfoDto> replayFiles = JSON.parseArray(replayRecord.getFileList(), ReplayFileInfoDto.class);

        ReplayFileInfoDto evtFileInfo = replayFiles.stream().
                filter(r -> StringUtils.equalsIgnoreCase(r.getFileType(), "evt")).
                findFirst().orElseThrow(() -> new ServiceException("evt 文件不存在"));

        if (CollectionUtils.isEmpty(evtFileInfo.getFiles())) {
            throw new ServiceException("evt 文件不存在");
        }
        return evtFileInfo;
    }

    @Override
    public String getLocalOutputDir(long id) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("回放记录不存在");
        }
        return replayRecord.getLocalOutputDir();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clear(Long id) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            return;
        }

        // 物理移除
        removeById(id);

        // 删除实际的回放文件
        List<ReplayFileInfoDto> replayFiles = JSON.parseArray(replayRecord.getFileList(), ReplayFileInfoDto.class);
        if (CollectionUtil.isNotEmpty(replayFiles)) {
            Set<Long> fileIdSet = new HashSet<>();
            for (ReplayFileInfoDto replayFileInfo : replayFiles) {
                fileIdSet.addAll(replayFileInfo.getFileIdSet());
            }
            if (CollectionUtil.isNotEmpty(fileIdSet)) {
                minioFeignClient.deleteBatch(fileIdSet.stream().map(String::valueOf).collect(Collectors.joining(",")));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recover(Long id) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("回放文件记录不存在");
        }

        // 判断重名
        LambdaQueryWrapper<ReplayRecord> queryWrapper = new LambdaQueryWrapper<ReplayRecord>()
                .eq(ReplayRecord::getName, replayRecord.getName())
                .eq(ReplayRecord::getType, replayRecord.getType())
                .eq(ReplayRecord::getIsDelete, CommonConstants.FALSE);
        int count = count(queryWrapper);
        if (count > 0) {
            throw new ServiceException("已存在重名回放文件记录，不能恢复该回放文件记录");
        }
        ReplayRecord update = new ReplayRecord();
        update.setId(id);
        update.setIsDelete(CommonConstants.FALSE);
        updateById(update);

        Long groupId = replayRecord.getGroupId();
        if (Objects.nonNull(groupId)) {
            ReplayRecordGroup group = replayRecordGroupService.getById(groupId);
            if (Objects.isNull(group)) {
                throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "回放记录分组获取失败");
            }
            // 分组已被删除，则恢复
            if (Objects.equals(group.getIsDeleted(), CommonConstants.TRUE)) {
                // 如果场景关联的想定库已被删除, 则尝试恢复想定库
                String groupName = group.getName();
                LambdaQueryWrapper<ReplayRecordGroup> query = new LambdaQueryWrapper<ReplayRecordGroup>()
                        .eq(ReplayRecordGroup::getName, groupName)
                        .eq(ReplayRecordGroup::getIsDeleted, CommonConstants.FALSE);
                if (replayRecordGroupService.count(query) > 0) {
                    // 分组名称重复不能恢复
                    throw new ServiceException("回放记录分组名称重复, 不能恢复该回放记录关联的回放记录分组");
                }
                ReplayRecordGroup updateG = new ReplayRecordGroup();
                updateG.setId(groupId);
                updateG.setIsDeleted(CommonConstants.FALSE);
                replayRecordGroupService.updateById(updateG);
            }
        }
    }

    @Override
    public Map<String, Integer> countReplayFile(List<String> batchIds) {
        if (CollectionUtil.isEmpty(batchIds)) {
            return Collections.emptyMap();
        }
        return this.baseMapper.countReplayFile(batchIds);
    }

    @Override
    public void setReplayConfig(ReplayRecordConfigSetRequest request) {
        ReplayConfig config = request.getConfig();

        ReplayRecord replayRecord = getById(request.getId());
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("回放记录不存在");
        }

        byte[] configJsonBytes = JSON.toJSONBytes(config);
        List<ReplayFileInfoDto> replayFiles = JSON.parseArray(replayRecord.getFileList(), ReplayFileInfoDto.class);
        int replayFileIdx = -1;
        long originalFileId = -1;
        for (int i = 0; i < replayFiles.size(); i++) {
            ReplayFileInfoDto replayFile = replayFiles.get(i);
            for (ReplayFileInfoDto.FileInfo file : replayFile.getFiles()) {
                if ("replay.vconfig".equals(file.getFileName())) {
                    replayFileIdx = i;
                    originalFileId = file.getFileId();
                    break;
                }
            }
        }

        String originalFilename = "replay.vconfig";
        String suffix = PicUtil.isValidReplayFileName(originalFilename);
        String message = "调用文件服务上传文件失败";
        MinioFileCommonVo resultData = ResultHandleUtil.handle(
                () -> minioFeignClient.addFileWithFileName(Constants.REPLAY_FILE_BUCKET, originalFilename, new ByteArrayInputStream(configJsonBytes)),
                message);
        if (Objects.isNull(resultData)) {
            log.error(message + ", 返回数据为空");
            throw new ServiceException(message + ", 返回数据为空");
        }

        if (replayFileIdx != -1) {
            replayFiles.remove(replayFileIdx);
        }

        ReplayFileInfoDto configFileSets = new ReplayFileInfoDto();
        configFileSets.setFileType(suffix);
        ReplayFileInfoDto.FileInfo configFile = new ReplayFileInfoDto.FileInfo(originalFilename, resultData.getId());
        configFileSets.setFiles(Collections.singletonList(configFile));
        replayFiles.add(configFileSets);

        String replayFilesJsonStr = JSON.toJSONString(replayFiles);
        replayRecord.setFileList(replayFilesJsonStr);

        updateById(replayRecord);

        if (originalFileId != -1) {
            minioFeignClient.delete(originalFileId);
        }
    }

    @Override
    public ReplayConfig getReplayConfig(long id) {
        Map<String, RFile> result = readFileInReplayFiles(id, true, f -> StringUtils.equals(f, "replay.vconfig"));
        byte[] data = result.getOrDefault("replay.vconfig", new RFile()).getData();
        if (data == null) {
            return new ReplayConfig();
        } else {
            return JSON.parseObject(data, ReplayConfig.class);
        }
    }

    @Override
    public DetectStrikeSequence getDetectStrikeSequence(long id, Long round) {
        List<List<DetectStrikeDataDeserializer.Event>> eventBatches = getDetectStrikeEventBatches(id, round);

        List<DetectStrikeSequence> detectStrikeSequences = new ArrayList<>();
        for (List<DetectStrikeDataDeserializer.Event> batch : eventBatches) {
            DetectStrikeSequence sequence = convertEventsToSequences(batch);
            detectStrikeSequences.add(sequence);
        }

        if (CollectionUtil.isEmpty(detectStrikeSequences)) {
            return new DetectStrikeSequence();
        }

        return detectStrikeSequences.get(0);
    }

    @Override
    public List<Integer> getDetectStrikeRounds(long id) {
        List<Integer> rounds = new ArrayList<>();

        Map<String, RFile> files = readFileInReplayFiles(id, false, f ->
                StringUtils.startsWith(f, "AssessmentData-Round"));
        for (String key : files.keySet()) {
            String name = FilenameUtils.getBaseName(key);
            String[] splits = StringUtils.split(name, "-");
            if (splits.length > 2) {
                rounds.add(Integer.parseInt(splits[2]));
            }
        }

        return rounds;
    }

    @Override
    public void genDetectStrikeSequence(List<Long> ids, String format, OutputStream out) throws Exception {
        Document document = new Document();
        DocumentBuilder builder = new DocumentBuilder(document);
        builder.getPageSetup().setPaperSize(PaperSize.A4);
        builder.getPageSetup().setOrientation(Orientation.PORTRAIT);
        builder.getPageSetup().setLeftMargin(42);
        builder.getPageSetup().setRightMargin(42);
        builder.getParagraphFormat().setAlignment(ParagraphAlignment.CENTER);

        builder.getParagraphFormat().setStyle(document.getStyles().get("Title"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(18);
        builder.write("侦察打击事件报告");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();


        com.aspose.words.List list = document.getLists().add(ListTemplate.NUMBER_DEFAULT);
        ListLevel level0 = list.getListLevels().get(0);
        level0.setNumberStyle(NumberStyle.SIMP_CHIN_NUM_1);
        level0.setNumberFormat("\u0000、");
        level0.setTrailingCharacter(ListTrailingCharacter.NOTHING);
        level0.setTextPosition(document.getFirstSection().getPageSetup().getLeftMargin() - builder.getParagraphFormat().getFirstLineIndent());
        level0.setTabPosition(level0.getTextPosition());

        builder.getListFormat().setList(list);
        builder.getListFormat().setListLevelNumber(0);

        for (int i = 0; i < ids.size(); i++) {
            List<List<DetectStrikeDataDeserializer.Event>> batches = getDetectStrikeEventBatches(ids.get(i), null);
            for (int j = 0; j < batches.size(); j++) {
                List<DetectStrikeDataDeserializer.Event> events = batches.get(j);
                int round = 1;
                if (CollectionUtil.isNotEmpty(events)) {
                    round = events.get(0).getRound();
                }
                writeDetectStrikeEventTable(events, i + 1, round, document, builder, list);
            }
        }

        if (org.apache.commons.lang3.StringUtils.equalsAnyIgnoreCase(format, "docx")) {
            document.save(out, SaveFormat.DOCX);
        } else if (org.apache.commons.lang3.StringUtils.equalsAnyIgnoreCase(format, "pdf")) {
            PdfSaveOptions pdfSaveOptions = new PdfSaveOptions();
            pdfSaveOptions.setCompliance(PdfCompliance.PDF_17);
            document.save(out, pdfSaveOptions);
        }
    }

    private void writeDetectStrikeEventTable(List<DetectStrikeDataDeserializer.Event> events,
                                             int idx,
                                             int round,
                                             Document document, DocumentBuilder builder,
                                             com.aspose.words.List list) throws Exception {
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(events)) {
            return;
        }

        String title = "侦打事件-轮次（" + round + "）-样本（" + idx + "）";
        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.getListFormat().setList(list);
        builder.write(title);
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Table table = builder.startTable();

        builder.getRowFormat().setHeightRule(HeightRule.AUTO);
        builder.getCellFormat().setVerticalAlignment(TableAlignment.CENTER);
        builder.getParagraphFormat().setAlignment(ParagraphAlignment.CENTER);

        builder.insertCell();
        builder.getCellFormat().setWidth(60);
        builder.write("目标名称");

        builder.insertCell();
        builder.getCellFormat().setWidth(80);
        builder.write("行为动作");

        builder.insertCell();
        builder.getCellFormat().setWidth(50);
        builder.write("源平台");

        builder.insertCell();
        builder.getCellFormat().setWidth(60);
        builder.write("源传感器");

        builder.insertCell();
        builder.getCellFormat().setWidth(50);
        builder.write("武器");

        builder.insertCell();
        builder.getCellFormat().setWidth(60);
        builder.write("打击结果");

        builder.insertCell();
        builder.write("开始时间（秒）");

        builder.insertCell();
        builder.write("结束时间（秒）");

        builder.insertCell();
        builder.write("间隔时长（秒）");
        builder.endRow();

        DecimalFormat df = new DecimalFormat("0.00");
        for (DetectStrikeDataDeserializer.Event event : events) {
            builder.insertCell();
            builder.getCellFormat().setWidth(60);
            builder.write(ensureNotNull(event.getTarget()));

            builder.insertCell();
            builder.getCellFormat().setWidth(80);
            builder.write(ensureNotNull(event.getAction()));

            builder.insertCell();
            builder.getCellFormat().setWidth(50);
            builder.write(ensureNotNull(event.getSource()));

            builder.insertCell();
            builder.getCellFormat().setWidth(60);
            builder.write(ensureNotNull(event.getSourceSensor()));

            builder.insertCell();
            builder.getCellFormat().setWidth(50);
            builder.write(ensureNotNull(event.getSourceWeapon()));

            builder.insertCell();
            builder.getCellFormat().setWidth(60);
            builder.write(ensureNotNull(event.getStrikeResult()));

            builder.insertCell();
            builder.write(Double.toString(event.getBeginTime()));

            builder.insertCell();
            builder.write(Double.toString(event.getEndTime()));

            builder.insertCell();
            builder.write(df.format(event.getEndTime() - event.getBeginTime()));

            builder.endRow();
        }

        table.autoFit(AutoFitBehavior.FIXED_COLUMN_WIDTHS);
        table.setAlignment(TableAlignment.CENTER);
        table.setTitle(title);

        builder.endTable();
        builder.getParagraphFormat().clearFormatting();
    }

    public List<DetectStrikeInterval> getDetectStrikeIntervalData(Long id, Long round) {
        List<List<DetectStrikeDataDeserializer.Event>> eventBatches = getDetectStrikeEventBatches(id, round);

        Set<String> targets = new LinkedHashSet<>();
        Map<String, Double> detectBeginTimeMap = new HashMap<>();
        Map<String, Double> strikeEndTimeMap = new HashMap<>();
        for (List<DetectStrikeDataDeserializer.Event> eventBatch : eventBatches) {
            for (DetectStrikeDataDeserializer.Event event : eventBatch) {
                String action = event.getAction();
                String target = event.getTarget();
                targets.add(target);

                switch (action) {
                    case "武器打击":
                        String strikeResult = event.getStrikeResult();
                        if ("KILLED".equals(strikeResult)) {
                            strikeEndTimeMap.put(target, event.getEndTime());
                        }
                        break;
                    case "传感器探测":
                        double beginTime = event.getBeginTime();
                        if (!detectBeginTimeMap.containsKey(target)) {
                            detectBeginTimeMap.put(target, beginTime);
                        }
                        break;
                }
            }
        }

        List<DetectStrikeInterval> intervals = new ArrayList<>();
        for (String target : targets) {
            Double detectBeginTime = detectBeginTimeMap.get(target);
            Double strikeEndTime = strikeEndTimeMap.get(target);

            if (detectBeginTime == null || strikeEndTime == null) {
                continue;
            }

            DetectStrikeInterval interval = new DetectStrikeInterval();
            interval.setTarget(target);
            interval.setInterval(strikeEndTime - detectBeginTime);

            intervals.add(interval);
        }

        return intervals;
    }

    @Override
    public List<String> getCollectDataSets(Long id) {
        Map<String, RFile> fileMap = readFileInReplayFiles(id, false,
                f -> f.startsWith("collect_") && f.endsWith(".csv")
        );
        List<String> names = new ArrayList<>();
        fileMap.forEach((k, v) -> {
            k = k.replace(".csv", "");
            names.add(k);
        });
        return names;
    }

    @Override
    public CollectDataGetResponse getCollectData(Long id, String name, int page, int pageSize) {
        Map<String, RFile> fileMap = readFileInReplayFiles(id, true,
                f -> f.equals(name + ".csv")
        );
        RFile file = fileMap.get(name + ".csv");
        CollectDataGetResponse response = new CollectDataGetResponse();

        ByteArrayInputStream bInput = new ByteArrayInputStream(file.getData());
        InputStreamReader sReader = new InputStreamReader(bInput);
        try {
            PageableCsvReader reader = new PageableCsvReader(sReader);

            int dataSize = reader.getDataSize();
            List<String> headers = reader.getHeaders();
            List<List<String>> data = reader.getData(page, pageSize);

            response.setHeaders(headers);
            response.setData(data);
            response.setTotalSize(dataSize);
        } catch (IOException e) {
            throw new ServiceException("CSV文件解析失败");
        }

        return response;
    }

    @Override
    public List<Integer> getSimulationRounds(long id) {
        List<Integer> rounds = new ArrayList<>();

        Map<String, RFile> files = readFileInReplayFiles(id, false, f ->
                StringUtils.startsWith(f, ".Round_"));
        for (String key : files.keySet()) {
            String[] splits = StringUtils.split(key, "_");
            if (splits.length > 1) {
                rounds.add(Integer.parseInt(splits[1]));
            }
        }

        return rounds;
    }

    @Override
    public List<NetworkTypology> getNetworkTypologyData(Long id, Long round) throws IOException {
        String fileName = "Round_" + round + "_NetworkData.txt";
        Map<String, RFile> files = readFileInReplayFiles(id, true, f ->
                StringUtils.equals(f, fileName));
        RFile networkDataFile = files.get(fileName);
        if (networkDataFile == null) {
            return null;
        }

        Reader reader = new InputStreamReader(new ByteArrayInputStream(networkDataFile.getData()));
        CsvDeserializer deserializer = new CsvDeserializer(reader);

        List<NetworkTypology> typologyList = deserializer.deserialize(NetworkTypology.class);
        return typologyList;
    }

    @Override
    public List<NetworkComm> getNetworkCommunicateData(Long id, Long round) throws IOException {
        String fileName = "Round_" + round + "_CommData.txt";
        Map<String, RFile> files = readFileInReplayFiles(id, true, f ->
                StringUtils.equals(f, fileName));
        RFile networkDataFile = files.get(fileName);
        if (networkDataFile == null) {
            return null;
        }

        Reader reader = new InputStreamReader(new ByteArrayInputStream(networkDataFile.getData()));
        CsvDeserializer deserializer = new CsvDeserializer(reader);

        List<NetworkComm> commList = deserializer.deserialize(NetworkComm.class);
        return commList;
    }

    @Override
    public List<DetectRateData> getDetectionRateData(Long id) throws IOException {
        String fileName = "detection_rate_data.csv";
        Map<String, RFile> files = readFileInReplayFiles(id, true, f ->
                StringUtils.equals(f, fileName));
        RFile detectRateDataFile = files.get(fileName);
        if (detectRateDataFile == null) {
            return null;
        }

        Reader reader = new InputStreamReader(new ByteArrayInputStream(detectRateDataFile.getData()));
        CsvDeserializer deserializer = new CsvDeserializer(reader);

        List<DetectRateData> detectRateData = deserializer.deserialize(DetectRateData.class);
        return detectRateData;
    }

    @Override
    public List<NetworkData> getNetworkData(Long id, Long round) throws IOException {
        String fileName = "Round_" + round + "_NetworkData.csv";
        Map<String, RFile> files = readFileInReplayFiles(id, true, f ->
                StringUtils.equals(f, fileName));
        RFile networkDataFile = files.get(fileName);
        if (networkDataFile == null) {
            return null;
        }

        Reader reader = new InputStreamReader(new ByteArrayInputStream(networkDataFile.getData()));
        CsvDeserializer deserializer = new CsvDeserializer(reader);

        List<NetworkData> networkData = deserializer.deserialize(NetworkData.class);
        return networkData;
    }

    @Override
    public KillChainList getKillChainData(Long id) {
        KillChainList chains = new KillChainList();

        LocalDateTime now = LocalDateTime.now();

        KillChain c1 = new KillChain();
        c1.setSteps(Arrays.asList("A", "B", "C", "目标"));
        c1.setStartTime(now.minusDays(1));
        c1.setDuration(50.44);
        chains.addChain(c1);

        KillChain c2 = new KillChain();
        c2.setStartTime(now.minusDays(2));
        c2.setSteps(Arrays.asList("D", "E", "F", "目标"));
        c2.setDuration(21);
        chains.addChain(c2);

        KillChain c3 = new KillChain();
        c3.setStartTime(now.minusDays(3));
        c3.setSteps(Arrays.asList("G", "H", "I", "目标"));
        c3.setDuration(23);
        chains.addChain(c3);

        KillChain c4 = new KillChain();
        c4.setStartTime(now.minusDays(4));
        c4.setSteps(Arrays.asList("J", "K", "L", "目标"));
        c4.setDuration(19);
        chains.addChain(c4);

        KillChain c5 = new KillChain();
        c5.setStartTime(now.minusDays(5));
        c5.setSteps(Arrays.asList("M", "N", "O", "目标"));
        c5.setDuration(12);
        chains.addChain(c5);

        return chains;
    }

    private static String ensureNotNull(String str) {
        if (StringUtils.isBlank(str) || str.equals("null")) {
            return "-";
        }
        return str;
    }

    private List<List<DetectStrikeDataDeserializer.Event>> getDetectStrikeEventBatches(long id, Long round) {
        Map<String, RFile> result = readFileInReplayFiles(id, true, f -> {
            if (round == null) {
                return StringUtils.startsWith(f, "AssessmentData-Round");
            } else {
                return StringUtils.equals(f, "AssessmentData-Round-" + round + ".txt");
            }
        });

        List<List<DetectStrikeDataDeserializer.Event>> eventBatches = new ArrayList<>();
        for (String key : result.keySet()) {
            byte[] data = result.getOrDefault(key, new RFile()).getData();
            if (data == null) {
                continue;
            }
            try {
                List<DetectStrikeDataDeserializer.Event> events =
                        DetectStrikeDataDeserializer.deserialize(key, new ByteArrayInputStream(data));
                eventBatches.add(events);

                Map<String, Double> killedTime = new HashMap<>();
                double maxEndTime = 0;
                for (DetectStrikeDataDeserializer.Event event : events) {
                    maxEndTime = Math.max(Math.max(event.getBeginTime(), event.getEndTime()), maxEndTime);

                    if (StringUtils.equals(event.getAction(), "武器打击") &&
                            StringUtils.equals(event.getStrikeResult(), "KILLED")) {
                        killedTime.put(event.getTarget(), event.getBeginTime());
                    }
                }

                for (DetectStrikeDataDeserializer.Event event : events) {
                    Double targetKilledTime = killedTime.get(event.getTarget());
                    if (event.getEndTime() == 0) {
                        if (targetKilledTime != null) {
                            event.setEndTime(targetKilledTime);
                        } else {
                            event.setEndTime(maxEndTime);
                        }
                    }
                }
            } catch (IOException e) {
                log.error("回放{}: 侦察打击数据反序列化失败", id, e);
                throw new ServiceException("侦察打击数据反序列化失败");
            }
        }

        return eventBatches;
    }

    private DetectStrikeSequence convertEventsToSequences(List<DetectStrikeDataDeserializer.Event> events) {
        DetectStrikeSequence targetSequence = new DetectStrikeSequence();
        for (DetectStrikeDataDeserializer.Event event : events) {
            String target = event.getTarget();
            String source = event.getSource();
            String action = event.getAction();
            double beginTime = event.getBeginTime();
            double endTime = event.getEndTime();

            DetectStrikeSequence.Sequence sequence = new DetectStrikeSequence.Sequence();
            sequence.setAction(action);
            sequence.setBeginTime(beginTime);
            sequence.setEndTime(endTime);

            targetSequence.addSequence(target, source, sequence);
        }
        return targetSequence;
    }

    @Data
    private static class RFile {
        private String name;
        private byte[] data;
    }

    private Map<String, RFile> readFileInReplayFiles(long id, boolean withData, Function<String, Boolean> filter) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("回放记录不存在");
        }

        List<ReplayFileInfoDto> replayFiles = JSON.parseArray(replayRecord.getFileList(), ReplayFileInfoDto.class);

        Map<String, RFile> files = new HashMap<>();
        for (ReplayFileInfoDto replayFile : replayFiles) {
            for (ReplayFileInfoDto.FileInfo file : replayFile.getFiles()) {
                if (filter.apply(file.getFileName())) {
                    RFile rFile = new RFile();
                    rFile.setName(file.getFileName());
                    if (!withData) {
                        files.put(file.getFileName(), rFile);
                        continue;
                    }

                    long configFileId = file.getFileId();
                    InputStream is = minioFeignClient.downloadFile(configFileId);
                    try {
                        byte[] data = IOUtils.toByteArray(is);
                        rFile.setData(data);
                        files.put(file.getFileName(), rFile);
                    } catch (Exception e) {
                        log.error("读取文件{}失败", configFileId, e);
                        throw new ServiceException("读取文件[" + configFileId + "]失败");
                    }
                }
            }
        }

        return files;
    }

    private void createOriginDataset(Map<String, ReplayFileInfoDto> fileMap) {
        List<Long> fileIds = new ArrayList<>();
        for (ReplayFileInfoDto fileGroup : fileMap.values()) {
            List<ReplayFileInfoDto.FileInfo> files = fileGroup.getFiles();
            if (files == null) {
                continue;
            }
            for (ReplayFileInfoDto.FileInfo file : files) {
                Long fileId = null;
                String fileName = file.getFileName();
                if (StringUtils.startsWith(fileName, "evaluate_") &&
                        StringUtils.endsWith(fileName, ".csv")) {
                    fileId = file.getFileId();
                }
                if (fileId == null) {
                    continue;
                }
                fileIds.add(fileId);
            }
        }
        MultiOriginDataSetImportRequest importRequest = new MultiOriginDataSetImportRequest();
        importRequest.setFileIds(fileIds);
        evaluateFeignClient.importMultiDataSets(importRequest);
    }

    @Override
    public void convertAERData(long id, AERConvertType type, OutputStream out) {
        File aerFile = null;
        Path outputFile = null;
        try {
            aerFile = downloadAER(id);

            String aerFileStr = aerFile.toPath().toAbsolutePath().normalize().toString();
            String outputFileStr;

            boolean ok;
            switch (type) {
                case COMMAND_CHAIN:
                    outputFile = Files.createTempFile("output-file", ".pdf");
                    outputFile.toFile().deleteOnExit();
                    outputFileStr = outputFile.toAbsolutePath().normalize().toString();
                    ok = GraphvizProUtil.exec("../../example_graph.py", aerFileStr, outputFileStr);
                    break;
                case MESSAGE_LIST:
                    outputFile = Files.createTempFile("output-file", ".txt");
                    outputFile.toFile().deleteOnExit();
                    outputFileStr = outputFile.toAbsolutePath().normalize().toString();
                    ok = GraphvizProUtil.exec("../../example_message_list.py", aerFileStr, outputFileStr);
                    break;
                case MESSAGE_DATA:
                    outputFile = Files.createTempFile("output-file", ".txt");
                    outputFile.toFile().deleteOnExit();
                    outputFileStr = outputFile.toAbsolutePath().normalize().toString();
                    ok = GraphvizProUtil.exec("../../example_print_message_data.py", aerFileStr, outputFileStr);
                    break;
                default:
                    throw new ServiceException("不支持的转换类型");
            }
            if (!ok) {
                throw new ServiceException("数据转换失败");
            }

            try (InputStream input = Files.newInputStream(outputFile)) {
                IOUtils.copy(input, out);
            }
        } catch (Exception e) {
            log.error("数据转换失败", e);
            throw new ServiceException("数据转换失败");
        } finally {
            if (aerFile != null) {
                FileUtils.deleteQuietly(aerFile);
            }
            if (outputFile != null) {
                FileUtils.deleteQuietly(outputFile.toFile());
            }
        }
    }

    @Override
    public void convertAERData0(Long id, Long aerAnalysisScriptId, HttpServletResponse response) throws Exception {

        String graphvizProHome = GraphvizProUtil.GRAPHVIZ_PRO_HOME;
        if (StringUtils.isBlank(graphvizProHome)) {
            throw new ServiceException("工作目录不存在");
        }

        File aerFile = null;
        Path outputFile = null;
        Path pyFile = Paths.get(graphvizProHome,UuidUtil.uuid() + ".py");
        Files.createFile(pyFile);
        try {
            aerFile = downloadAER(id);
            AerAnalysisScript analysisScript = aerAnalysisScriptService.getById(aerAnalysisScriptId);
            ResponseUtils.downloadResponseHeader("converted." + analysisScript.getOutputFormat(),response);

            if (FileTypeEnum.isPDF(analysisScript.getOutputFormat())) {
                response.setContentType("application/pdf");
            }


            Files.write(pyFile,analysisScript.getScript().getBytes(StandardCharsets.UTF_8));

            String aerFileStr = aerFile.toPath().toAbsolutePath().normalize().toString();
            String outputFileStr;

            outputFile = Files.createTempFile("output-file", "." + analysisScript.getOutputFormat());
            outputFile.toFile().deleteOnExit();
            outputFileStr = outputFile.toAbsolutePath().normalize().toString();
            boolean ok = GraphvizProUtil.exec(pyFile.toAbsolutePath().toString(), aerFileStr, outputFileStr);

            if (!ok) {
                throw new ServiceException("数据转换失败");
            }

            try (InputStream input = Files.newInputStream(outputFile)) {
                IOUtils.copy(input, response.getOutputStream());
            }
        } catch (Exception e) {
            log.error("数据转换失败", e);
            throw new ServiceException("数据转换失败");
        } finally {
            if (aerFile != null) {
                FileUtils.deleteQuietly(aerFile);
            }
            if (outputFile != null) {
                FileUtils.deleteQuietly(outputFile.toFile());
            }
            FileUtils.deleteQuietly(pyFile.toFile());
        }
    }

    @Override
    public ReplayRecordVo getReplayRecordVO(Long replayRecordId) {
        ReplayRecord replayRecord = getById(replayRecordId);
        Map<Long, List<ReplayFileInfo>> replayFileInfoMap = getReplayFileInfo(Collections.singletonList(replayRecord));

        ReplayRecordVo replayRecordVo = replayRecordConvert.toVo(replayRecord);
        replayRecordVo.setFileList(replayFileInfoMap.get(replayRecordId));
        return replayRecordVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReplayFileByExperimentBatchId(List<String> batchIds) {
        LambdaQueryWrapper<ReplayRecord> queryWrapper = Wrappers.lambdaQuery(ReplayRecord.class)
                .in(ReplayRecord::getExperimentBatchId, batchIds);
        List<ReplayRecord> list = list(queryWrapper);
        if (CollUtils.isEmpty(list)) {
            return;
        }
        Long userId = LoginUtil.currentUserId();
        for (ReplayRecord replayRecord : list) {
            delete(replayRecord.getId(),userId);
        }
    }

    @Override
    public List<ReplayRecordVo> listAll(ReplayRecordSearchForm form, Long userId) {
        List<ReplayRecord> records = this.list(
                new QueryWrapper<ReplayRecord>().lambda()
                        .eq(ReplayRecord::getIsDelete, 0)
                        .eq(BaseUtils.isNotEmpty(form.getExperimentBatchId()), ReplayRecord::getExperimentBatchId, form.getExperimentBatchId())
                        .like(BaseUtils.isNotEmpty(form.getKeyword()), ReplayRecord::getName, form.getKeyword())
                        .eq(ReplayRecord::getUserId, userId));

        Set<Long> designIds = records.parallelStream().filter(a -> StringUtils.isNotBlank(a.getExperimentBatchId())).map(a -> {
            String experimentBatchId = a.getExperimentBatchId();
            return Long.parseLong(experimentBatchId.substring(0, experimentBatchId.indexOf("#")));
        }).collect(Collectors.toSet());
        Map<Long, ExperimentDesignVo> designInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(designIds)) {
            designInfoMap.putAll(designProvider.listByIds(designIds).stream()
                    .map(a -> BeanUtil.copyProperties(a, ExperimentDesignVo.class))
                    .collect(Collectors.toMap(ExperimentDesignVo::getId, a -> a)));
        }

        // 补充groupName
        Map<Long, String> groupMap = getGroupMap(records);
        Map<Long, List<ReplayFileInfo>> replayFileInfo = getReplayFileInfo(records);

        List<ReplayRecordVo> voList = records.stream().map(record -> {
            Long recordId = record.getId();

            ReplayRecordVo vo = replayRecordConvert.toVo(record);
            vo.setFileList(replayFileInfo.get(recordId));
            vo.setGroupName(groupMap.get(recordId));

            String experimentBatchId = record.getExperimentBatchId();
            if (StringUtils.isNotBlank(experimentBatchId)) {
                Long designId = Long.parseLong(experimentBatchId.substring(0, experimentBatchId.indexOf("#")));
                ExperimentDesignVo experimentDesignVo = designInfoMap.get(designId);
                if (Objects.nonNull(experimentDesignVo)) {
                    vo.setExperimentName(experimentDesignVo.getName());
                }
            }
            return vo;
        }).collect(Collectors.toList());
        return voList;
    }

    @Override
    public Long getEvaDataFileId(Long replayId) {
        ReplayRecord byId = getById(replayId);
        if (byId == null || !Integer.valueOf(0).equals(byId.getIsDelete())) {
            throw new ServiceException("回放记录不存在");
        }
        UserDataAccessUtil.requireOwner(byId.getUserId(), "训练回放记录");
        List<ReplayFileInfoDto> replayFiles = JSON.parseArray(byId.getFileList(), ReplayFileInfoDto.class);

        for (ReplayFileInfoDto replayFile : replayFiles) {
            for (ReplayFileInfoDto.FileInfo file : replayFile.getFiles()) {
                if (org.apache.commons.lang3.StringUtils.endsWith(file.getFileName(), ".csv")) {
                    return file.getFileId();
                }
            }
        }
        return null;
    }

    @Override
    public Long queryScenarioId(String fileName) {
        LambdaQueryWrapper<ReplayRecord> wrapper = new LambdaQueryWrapper<ReplayRecord>()
                .eq(ReplayRecord::getName, fileName)
                .eq(ReplayRecord::getIsDelete, CommonConstants.FALSE);
        return resolveScenarioId(list(wrapper));
    }

    Long resolveScenarioId(List<ReplayRecord> replayRecords) {
        if (CollectionUtil.isEmpty(replayRecords)) {
            throw new ServiceException("回放记录不存在");
        }
        List<Long> scenarioIds = replayRecords.stream()
                .map(ReplayRecord::getSourceId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (scenarioIds.isEmpty()) {
            throw new ServiceException("回放记录未关联场景");
        }
        if (scenarioIds.size() > 1) {
            throw new ServiceException("存在多条同名回放记录，且关联了不同场景");
        }
        return scenarioIds.get(0);
    }

    public File downloadAER(long id) {
        ReplayRecord replayRecord = getById(id);
        if (Objects.isNull(replayRecord)) {
            throw new ServiceException("回放记录不存在");
        }

        List<ReplayFileInfoDto> replayFiles = JSON.parseArray(replayRecord.getFileList(), ReplayFileInfoDto.class);
        for (ReplayFileInfoDto replayFile : replayFiles) {
            for (ReplayFileInfoDto.FileInfo file : replayFile.getFiles()) {
                if (org.apache.commons.lang3.StringUtils.endsWith(file.getFileName(), ".aer")) {
                    Long fileId = file.getFileId();
                    Path tmpFile;
                    try (InputStream input = minioFeignClient.downloadFile(fileId)) {
                        try {
                            tmpFile = Files.createTempFile("aer-file", ".aer");
                            tmpFile.toFile().deleteOnExit();
                            IOUtils.copy(input, Files.newOutputStream(tmpFile));
                            return tmpFile.toFile();
                        } catch (IOException e) {
                            log.error("临时文件创建失败", e);
                            throw new ServiceException("临时文件创建失败");
                        }
                    } catch (IOException e) {
                        log.error("读取文件{}失败", fileId, e);
                        throw new ServiceException("读取文件[" + fileId + "]失败");
                    }
                }
            }
        }
        throw new ServiceException("AER 文件不存在");
    }

}
