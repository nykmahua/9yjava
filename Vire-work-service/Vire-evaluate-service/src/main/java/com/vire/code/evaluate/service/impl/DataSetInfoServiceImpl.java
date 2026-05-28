package com.vire.code.evaluate.service.impl;

import cn.hutool.cache.impl.TimedCache;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReadConfig;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.common.ResultPage;
import com.vire.code.base.entity.form.PageQuery;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.ParallelUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.consts.DataInfoSourceType;
import com.vire.code.evaluate.consts.DataSetSourceType;
import com.vire.code.evaluate.consts.enums.FileDataTypeEnum;
import com.vire.code.evaluate.entity.convert.DataSetInfoConvert;
import com.vire.code.evaluate.entity.convert.EvaluationDataConvert;
import com.vire.code.evaluate.entity.convert.EvaluationDataInfoConvert;
import com.vire.code.evaluate.entity.excel.EvaluateDataImport;
import com.vire.code.evaluate.entity.form.*;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.*;
import com.vire.code.evaluate.mapper.DataSetInfoMapper;
import com.vire.code.evaluate.mapper.EvaluationFileDataMapper;
import com.vire.code.evaluate.mapper.EvalutionDataInfoMapper;
import com.vire.code.evaluate.mapper.EvalutionDataMapper;
import com.vire.code.evaluate.service.IDataItemInfoService;
import com.vire.code.evaluate.service.IDataSetInfoService;
import com.vire.code.evaluate.service.IEvaluationDataInfoService;
import com.vire.code.evaluate.service.IEvaluationDataService;
import com.vire.code.evaluate.utils.TmpUtil;
import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 数据集信息 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
@Slf4j
public class DataSetInfoServiceImpl extends ServiceImpl<DataSetInfoMapper, DataSetInfo> implements IDataSetInfoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataSetInfoServiceImpl.class);

    /**
     * 100s过期
     */
    public static final int TIME_OUT = 100_000;

    //缓存数据集信息
    private final TimedCache<String, DataSetInfo> dataSetInfoTimedCache = new TimedCache<>(TIME_OUT);
    //缓存想定信息
    private final TimedCache<Long, JsonNode> scenarioInfoCache = new TimedCache<>(TIME_OUT);
    //缓存评估数据信息
    private final TimedCache<String, EvaluationDataInfo> evaluateInfoCache = new TimedCache<>(TIME_OUT);
    //缓存数据项 englishName-itemInfo
    private volatile Map<String, DataItemInfo> itemNameIdMap;

    @Autowired
    private ScenarioFeignClient scenarioFeignClient;
    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private IDataItemInfoService dataItemInfoService;
    @Autowired
    private IEvaluationDataService evaluationDataService;
    @Autowired
    private IEvaluationDataInfoService evaluationDataInfoService;

    @Autowired
    private EvaluationFileDataMapper evaluationFileDataMapper;
    @Autowired
    private EvalutionDataInfoMapper evalutionDataInfoMapper;
    @Autowired
    private EvalutionDataMapper evalutionDataMapper;

    @Autowired
    private DataSetInfoConvert dataSetInfoConvert;
    @Autowired
    private EvaluationDataInfoConvert evaluationDataInfoConvert;
    @Autowired
    private EvaluationDataConvert evaluationDataConvert;

    @Autowired
    private XMinioClient xMinioClient;


    @Override
    public List<TroopTreeVo> troopTree(Integer dataSetId) {
        List<EvaluationDataInfo> dataInfoList = evaluationDataInfoService.lambdaQuery().eq(EvaluationDataInfo::getDataSetId, dataSetId).list();

        List<String> modulePaths = dataInfoList.stream()
                .map(EvaluationDataInfo::getModulePath)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());
        List<String> platformNames = modulePaths.stream()
                .map(e -> e.split(">")[0])
                .collect(Collectors.toList());

        List<TroopTreeVo> platforms = platformNames.stream().map(name -> {
            TroopTreeVo treeVo = new TroopTreeVo();
            treeVo.setName(name);
            treeVo.setModulePath(name);
            return treeVo;
        }).collect(Collectors.toList());

        Map<String, TroopTreeVo> platformMap = CommonUtil.toMap(platforms, TroopTreeVo::getModulePath);

        //生成组件或平台数据vo
        for (String modulePath : modulePaths) {
            if (StringUtils.isEmpty(modulePath)) {
                continue;
            }
            String[] split = modulePath.split(">", 2);
            if (split.length == 1) {
                //平台
                continue;
            }
            TroopTreeVo treeVo = new TroopTreeVo();
            treeVo.setName(split[1]);
            treeVo.setModulePath(modulePath);

            TroopTreeVo parentPlatform = platformMap.get(split[0]);
            parentPlatform.addChild(treeVo);
        }

        return platforms;
    }

    @Override
    public ResultPage<DataSetInfoVo> query(DataSetQueryRequest request) {
        String keyword = request.getKeyword();

        LambdaQueryWrapper<DataSetInfo> query = Wrappers.lambdaQuery(DataSetInfo.class).orderByDesc(DataSetInfo::getId);
        if (StringUtils.isNotBlank(keyword)) {
            query.like(DataSetInfo::getName, keyword);
        }

        Page<DataSetInfo> dataSetInfoPage = baseMapper.selectPage(request.page(), query);
        return ResultPage.fromPage(dataSetInfoPage,
                dataSetInfo -> dataSetInfoConvert.toVo(dataSetInfo)
        );
    }

    @Override
    public List<EvaluationDataInfoVo> getEvaluationDataInfo(Integer dataSetId) {
        LambdaQueryWrapper<EvaluationDataInfo> query = Wrappers.<EvaluationDataInfo>lambdaQuery()
                .eq(EvaluationDataInfo::getDataSetId, dataSetId);
        List<EvaluationDataInfo> evaluationDataInfoList = evalutionDataInfoMapper.selectList(query);
        return evaluationDataInfoConvert.toVo(evaluationDataInfoList);
    }

    @Override
    public ResultPage<EvaluationDataVo> getEvaluationData(Integer dataSetId, Integer dataInfoId, EvaluationDataQueryRequest request) {
        LambdaQueryWrapper<EvaluationData> query = Wrappers.<EvaluationData>lambdaQuery()
                .eq(EvaluationData::getEvaluationDataId, dataInfoId);
        Page<EvaluationData> evaluationData = evalutionDataMapper.selectPage(request.page(), query);
        return ResultPage.fromPage(evaluationData, data -> evaluationDataConvert.toVo(data));
    }

    @Override
    public List<DataSetInfoVo> getAll() {
        List<DataSetInfo> list = lambdaQuery().list();
        return BeanUtil.copyToList(list, DataSetInfoVo.class);
    }

    @Override
    public EvaluationDataSetTableVo getData(long id, PageQuery pageQuery) {
        List<TableHeader> headers = getHeaders(id);
        List<String> headerNames = headers.stream().map(TableHeader::getName).collect(Collectors.toList());

        List<List<Double>> rows = new ArrayList<>();
        long total = 0;
        boolean timeRowAdded = false;
        for (TableHeader tableHeader : headers) {
            Integer dataInfoId = tableHeader.getId();
            TableRow row = getRow(dataInfoId, pageQuery);
            if (row == null) {
                continue;
            }

            if (!timeRowAdded) {
                List<Double> timeRow = row.getTime();
                if (timeRow == null) {
                    continue;
                }
                rows.add(timeRow);
                timeRowAdded = true;
            }
            rows.add(row.getValues());
            total = row.getTotal();
        }

        EvaluationDataSetTableVo evaluationDataSetTableVo = new EvaluationDataSetTableVo();
        evaluationDataSetTableVo.setHeaders(headerNames);
        evaluationDataSetTableVo.setValues(rows);
        evaluationDataSetTableVo.setTotal(total);

        return evaluationDataSetTableVo;
    }

    @AllArgsConstructor
    @Data
    private static class TableHeader {
        private Integer id;
        private String name;
    }

    private List<TableHeader> getHeaders(Long id) {
        LambdaQueryWrapper<EvaluationDataInfo> dataInfoQuery = Wrappers.<EvaluationDataInfo>lambdaQuery()
                .eq(EvaluationDataInfo::getDataSetId, id)
                .orderByAsc(EvaluationDataInfo::getId);
        List<EvaluationDataInfo> dataInfoList = evalutionDataInfoMapper.selectList(dataInfoQuery);
        List<TableHeader> headers = new ArrayList<>();
        headers.add(new TableHeader(-1, "Time"));
        for (EvaluationDataInfo originDataInfo : dataInfoList) {
            headers.add(new TableHeader(originDataInfo.getId(), originDataInfo.getName()));
        }
        return headers;
    }

    @AllArgsConstructor
    @Data
    private static class TableRow {
        private long total;
        private List<Double> time;
        private List<Double> values;
    }

    private TableRow getRow(Integer dataInfoId, PageQuery pageQuery) {
        if (dataInfoId == -1) {
            return null;
        }

        LambdaQueryWrapper<EvaluationData> dataQuery = Wrappers.<EvaluationData>lambdaQuery()
                .eq(EvaluationData::getEvaluationDataId, dataInfoId)
                .orderByAsc(EvaluationData::getId);
        Page<EvaluationData> originData = evalutionDataMapper.selectPage(pageQuery.page(), dataQuery);

        List<Double> time = new ArrayList<>();
        List<Double> cols = new ArrayList<>();
        for (EvaluationData datum : originData.getRecords()) {
            time.add(datum.getTime());
            cols.add(datum.getData());
        }
        long total = originData.getTotal();

        return new TableRow(total, time, cols);
    }

    @Override
    public Integer create(DataSetInfoCreateRequest request) {
        requireUniqueName(null, request.getName());

        DataSetInfo dataSetInfo = dataSetInfoConvert.toEntity(request);
        baseMapper.insert(dataSetInfo);
        return dataSetInfo.getId();
    }

    @Override
    public void modify(Integer id, DataSetInfoModifyRequest request) {
        requireUniqueName(id, request.getName());

        DataSetInfo dataSetInfo = dataSetInfoConvert.toEntity(request);
        baseMapper.updateById(dataSetInfo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer importDataset(InputStream input, String name) {
        List<EvaluateDataImport> evaluateData = new ArrayList<>();
        EasyExcel.read(input, EvaluateDataImport.class, new ReadListener<EvaluateDataImport>() {
            @Override
            public void invoke(EvaluateDataImport evaluateDataImport, AnalysisContext analysisContext) {
                evaluateData.add(evaluateDataImport);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext analysisContext) {

            }
        }).excelType(ExcelTypeEnum.XLSX).sheet(0).doRead();

        return importDataset(evaluateData, name);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer importDataset(List<EvaluateDataImport> evaluateData, String name) {
        requireUniqueName(null, name);

        // 创建数据集
        DataSetInfoCreateRequest dataSetInfoCreateRequest = new DataSetInfoCreateRequest();
        dataSetInfoCreateRequest.setName(name);
        Integer datasetId = create(dataSetInfoCreateRequest);

        // 创建数据项
        Map<String, Integer> itemMap = new HashMap<>();
        for (EvaluateDataImport evaluateDatum : evaluateData) {
            String itemName = evaluateDatum.getDataItemName();
            if (itemMap.containsKey(itemName)) {
                continue;
            }

            EvaluationDataInfo dataInfo = new EvaluationDataInfo();
            dataInfo.setName(itemName);
            dataInfo.setSourceType(DataInfoSourceType.EXTERNAL);
            dataInfo.setDataSetId(datasetId);
            evalutionDataInfoMapper.insert(dataInfo);

            itemMap.put(evaluateDatum.getDataItemName(), dataInfo.getId());
        }

        List<EvaluationData> evaluationDataBatch = new ArrayList<>();
        for (EvaluateDataImport evaluateDatum : evaluateData) {
            String itemName = evaluateDatum.getDataItemName();
            Double time = evaluateDatum.getTime();
            Double value = evaluateDatum.getValue();
            Integer itemId = itemMap.get(itemName);

            EvaluationData eData = new EvaluationData();
            eData.setEvaluationDataId(itemId);
            eData.setTime(time);
            eData.setData(value);

            evaluationDataBatch.add(eData);
        }

        if (!evaluationDataBatch.isEmpty()) {
            evaluationDataService.saveBatch(evaluationDataBatch);
        }

        return datasetId;
    }

    private void requireUniqueName(Integer id, String name) {
        LambdaQueryWrapper<DataSetInfo> query = Wrappers.<DataSetInfo>lambdaQuery()
                .eq(DataSetInfo::getName, name);
        if (id != null) {
            query = query.ne(DataSetInfo::getId, id);
        }
        Integer count = baseMapper.selectCount(query);
        if (count > 0) {
            throw new ServiceException("数据集名称[" + name + "]重复");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void remove(Integer id) {
        LambdaQueryWrapper<EvaluationDataInfo> evaluationDataInfoQuery = Wrappers.<EvaluationDataInfo>lambdaQuery()
                .eq(EvaluationDataInfo::getDataSetId, id);
        List<EvaluationDataInfo> evaluationDataInfoList = evalutionDataInfoMapper.selectList(evaluationDataInfoQuery);
        if (!evaluationDataInfoList.isEmpty()) {
            Set<Integer> evaluationDataInfoIdSet = new HashSet<>();
            for (EvaluationDataInfo evaluationDataInfo : evaluationDataInfoList) {
                evaluationDataInfoIdSet.add(evaluationDataInfo.getId());
            }
            evalutionDataMapper.delete(
                    Wrappers.<EvaluationData>lambdaQuery()
                            .in(EvaluationData::getEvaluationDataId, evaluationDataInfoIdSet)
            );
            evalutionDataInfoMapper.deleteBatchIds(evaluationDataInfoIdSet);
        }
        baseMapper.deleteById(id);
    }

    private DataSetInfo getDataSetInfo(Long scenarioId, Long startTime, Long endTime) {
        return dataSetInfoTimedCache.get(scenarioId + "_" + startTime, true,
                () -> createDataSetInfo(scenarioId, startTime, endTime));
    }

    private DataSetInfo createDataSetInfo(Long scenarioId, Long startTime, Long endTime) {
        LocalDateTime startLocalDateTime = DateUtil.date(startTime * 1000L).toLocalDateTime();
        LocalDateTime endLocalDateTime = null;
        if (endTime != null) {
            endLocalDateTime = DateUtil.date(endTime * 1000L).toLocalDateTime();
        }
        String format = DateUtil.format(startLocalDateTime, "yyyy-MM-dd HH:mm:ss");

        DataSetInfo dataSetInfo = new DataSetInfo();
        dataSetInfo.setDataSource(DataSetSourceType.SCENARIO);
        //id+时间作为名称
        JsonNode scenarioInfo = getScenarioInfo(scenarioId);
        if (scenarioInfo == null) {
            dataSetInfo.setName(scenarioId + "_" + format);
        } else {
            dataSetInfo.setName(scenarioInfo.get("scenarioName").asText() + "_" + format);
        }
        dataSetInfo.setBeginTime(startLocalDateTime);
        dataSetInfo.setScenarioId(scenarioId);
        dataSetInfo.setEndTime(endLocalDateTime);
        save(dataSetInfo);
        return dataSetInfo;
    }

    private JsonNode getScenarioInfo(Long scenarioId) {
        return scenarioInfoCache.get(scenarioId, true, () -> {
            Result<JsonNode> info = scenarioFeignClient.info(scenarioId);
            if (info.isSuccess() && !info.getData().isNull()) {
                return info.getData();
            }
            return null;
        });
    }

    private Map<String, DataItemInfo> getItemNameIdMap() {
        if (itemNameIdMap != null) {
            return itemNameIdMap;
        }
        synchronized (this) {
            if (itemNameIdMap != null) {
                return itemNameIdMap;
            }
            List<DataItemInfo> list = dataItemInfoService.list();
            itemNameIdMap = CommonUtil.toMap(list, DataItemInfo::getEnglishName);
            return itemNameIdMap;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveSimulationData(JsonNode simulationData) {
        Long scenarioId = simulationData.get("scenarioId").asLong();
        Long startTime = simulationData.get("simulationFlag").asLong();

        //写入数据集
        DataSetInfo dataSetInfo = getDataSetInfo(scenarioId, startTime, null);

        //读取数据项信息到缓存
        getItemNameIdMap();

        //拆分准备数据
        double time = simulationData.get("time").asDouble();
        JsonNode data = simulationData.get("data");
        ArrayList<EvaluationData> evaluationDataList = new ArrayList<>();
        for (JsonNode platform : data) {
            JsonNode platformData = platform.get("data");
            String platformName = platform.get("platformName").asText();
            addEvaluateData(evaluationDataList, platformName, platformData, time, dataSetInfo.getId(), DataInfoSourceType.PLATFORM);
            for (JsonNode component : platform.get("components")) {
                JsonNode componentData = component.get("data");
                String componentName = component.get("name").asText();
                String modulePath = platformName + ">" + componentName;
                addEvaluateData(evaluationDataList, modulePath, componentData, time, dataSetInfo.getId(), DataInfoSourceType.MODULE);
            }
        }

        //写入数据
        evaluationDataService.saveBatch(evaluationDataList);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveSimulationData(SaveSimulationDataCsvZipPara para) throws IOException {
        MultipartFile zipFile = para.getFile();
        if (zipFile.isEmpty()) {
            log.info("上传的压缩文件是空文件，已忽略请求");
            return;
        }

        Path tmpPath = TmpUtil.getEvaluateUuidDir().resolve(Optional.ofNullable(para.getFile().getOriginalFilename()).orElse("file.zip"));
        Files.createDirectories(tmpPath.getParent());
        para.getFile().transferTo(tmpPath.toFile());
        File unzipDir;
        try {
            unzipDir = ParallelUtil.unzip(tmpPath.toFile(), TmpUtil.getEvaluateUuidDir().toFile(), Charset.defaultCharset());
        } finally {
            FileUtil.del(tmpPath);
        }

        try {
            ArrayList<File> files = new ArrayList<>();
            FileUtil.walkFiles(unzipDir, f -> {
                String suffix = FileUtil.getSuffix(f).toUpperCase();
                boolean match = Arrays.stream(FileDataTypeEnum.values()).anyMatch(e -> e.name().equalsIgnoreCase(suffix));
                if (match) {
                    FileDataTypeEnum.valueOf(suffix);
                    files.add(f);
                } else {
                    if (log.isDebugEnabled()) {
                        log.debug("文件格式错误，忽略上传的文件:{}", f);
                    }
                }
            });

            // 创建数据集
            DataSetInfo dataSetInfo = getDataSetInfo(para.getScenarioId(), para.getStartTime(), para.getEndTime());
            CsvReadConfig csvReadConfig = CsvReadConfig.defaultConfig().setHeaderLineNo(0);

            ArrayList<EvaluationData> evaluationDataList = new ArrayList<>();
            for (File file : files) {
                CsvData csvData = CsvUtil.getReader(csvReadConfig).read(file, StandardCharsets.UTF_8);
                List<CsvRow> rows = csvData.getRows();
                for (CsvRow row : rows) {
                    String name = row.get(0);
                    double time = Double.parseDouble(row.get(1));
                    String value = row.get(2);
                    createEvaluateData(evaluationDataList, name, time, value, dataSetInfo.getId());
                }
            }
            //写入数据
            evaluationDataService.saveBatch(evaluationDataList);
        } finally {
            try {
                FileUtil.del(unzipDir);
            } catch (IORuntimeException e) {
                log.error("删除仿真采集数据CSV文件失败", e);
            }
        }
    }

    @SneakyThrows
    @Override
    public void saveSimulationDataCsvZip(SaveSimulationDataCsvZipPara para) {
        MultipartFile zipFile = para.getFile();
        if (zipFile.isEmpty()) {
            log.info("上传的压缩文件是空文件，已忽略请求");
            return;
        }

        Path tmpPath = TmpUtil.getEvaluateUuidDir().resolve(Optional.ofNullable(para.getFile().getOriginalFilename()).orElse("file.zip"));
        Files.createDirectories(tmpPath.getParent());
        para.getFile().transferTo(tmpPath.toFile());
        File unzipDir;
        try {
            unzipDir = ParallelUtil.unzip(tmpPath.toFile(), TmpUtil.getEvaluateUuidDir().toFile(), Charset.defaultCharset());
        } finally {
            FileUtil.del(tmpPath);
        }
        try {
            ArrayList<File> files = new ArrayList<>();
            FileUtil.walkFiles(unzipDir, f -> {
                String suffix = FileUtil.getSuffix(f).toUpperCase();
                boolean match = Arrays.stream(FileDataTypeEnum.values()).anyMatch(e -> e.name().equalsIgnoreCase(suffix));
                if (match) {
                    FileDataTypeEnum.valueOf(suffix);
                    files.add(f);
                } else {
                    if (log.isDebugEnabled()) {
                        log.debug("文件格式错误，忽略上传的文件:{}", f);
                    }
                }
            });

            //创建数据集
            DataSetInfo dataSetInfo = getDataSetInfo(para.getScenarioId(), para.getStartTime(), para.getEndTime());
//            DataSetInfo dataSetInfo = createDataSetInfo(para.getScenarioId(), para.getStartTime(), para.getEndTime());
            //存储所有文件到数据库
            CsvReadConfig csvReadConfig = CsvReadConfig.defaultConfig().setHeaderLineNo(0);
            for (File file : files) {
                EvaluationFileData data = new EvaluationFileData();
                String suffix = FileUtil.getSuffix(file).toUpperCase();
                FileDataTypeEnum fileType = FileDataTypeEnum.valueOf(suffix);
                data.setFileType(fileType);
                data.setDataSetId(Long.valueOf(dataSetInfo.getId()));
                data.setFileName(file.getName());
                List<String> header = CsvUtil.getReader(csvReadConfig).read(file, StandardCharsets.UTF_8).getHeader();
                if (header == null || header.isEmpty()) {
                    throw new ServiceException("文件没有标题:" + file.getName());
                }
                data.setItemFor(header.get(0));
                data.setItemName(header.get(1));
                String csvData = FileUtil.readUtf8String(file);
                data.setFileContent(csvData);
                evaluationFileDataMapper.insert(data);
            }
            log.info("存储仿真采集数据CSV文件成功,共{}条", files.size());
        } finally {
            try {
                FileUtil.del(unzipDir);
            } catch (IORuntimeException e) {
                log.error("删除仿真采集数据CSV文件失败", e);
            }
        }

    }

    @Override
    public Set<String> getDataSetItemNames(Integer dataSetId) {
        QueryWrapper<EvaluationDataInfo> query = new QueryWrapper<>();
        query.eq("DATA_SET_ID", dataSetId);
        query.select("DISTINCT NAME");
        List<EvaluationDataInfo> items = evaluationDataInfoService.list(query);
        Set<String> itemNames = new HashSet<>();
        for (EvaluationDataInfo item : items) {
            itemNames.add(item.getName());
        }
        return itemNames;
    }

    @Override
    public ExcelDatasetUploadResponse uploadExcelDataset(InputStream is, String filename) throws IOException {
        Path filePath = saveToFile(is, filename);
        Set<String> items = getItems(filePath);
        MinioFileCommonVo minioFile = xMinioClient.upload("temp", filePath.toFile());
        ExcelDatasetUploadResponse response = new ExcelDatasetUploadResponse();
        response.setFileId(minioFile.getId());
        response.setItems(items);
        FileUtils.deleteQuietly(filePath.toFile());
        return response;
    }

    // 获取数据项
    private Set<String> getItems(Path filePath) {
        Workbook workbook = ExcelUtil.parseWorkbook(filePath.toFile());
        Sheet sheet = workbook.getSheetAt(0);
        if (sheet == null) {
            return null;
        }
        Set<String> items = new HashSet<>();
        for (Row row : sheet) {
            if (row.getRowNum() == 0) {
                continue;
            }
            Cell cell = row.getCell(0);
            if (cell == null) {
                continue;
            }
            String item = cell.getStringCellValue();
            if (!StringUtils.isBlank(item)) {
                items.add(item);
            }
        }
        try {
            workbook.close();
        } catch (IOException e) {
            log.error("文件{}关闭异常", filePath, e);
            throw new ServiceException("文件关闭异常");
        }
        return items;
    }

    private Path saveToFile(InputStream is, String filename) throws IOException {
        Path dir = Files.createTempDirectory("vire");
        Path filePath = dir.resolve(filename);
        IOUtils.copyLarge(is, Files.newOutputStream(filePath));
        return filePath;
    }

    private void addEvaluateData(List<EvaluationData> evaluationDataList, String modulePath, JsonNode data, double time, Integer dataSetId, int sourceType) {
        if (data == null || data.isArray()) {
            return;
        }

        data.fields().forEachRemaining((e) -> {
            //读取数据
            String key = e.getKey();
            double value = e.getValue().asDouble(0);
            //验证数据项是否在数据集中存在
            EvaluationDataInfo info = getEvaluateInfoByName(key, modulePath, dataSetId, sourceType);
            if (info == null) {
                return;
            }
            //保存数据
            EvaluationData evaluationData = new EvaluationData();
            evaluationData.setEvaluationDataId(info.getId());
            evaluationData.setData(value);
            evaluationData.setTime(time);
            evaluationDataList.add(evaluationData);
        });

    }

    private EvaluationDataInfo getEvaluateInfoByName(String englishName, String modulePath, Integer dataSetId, int sourceType) {
        String key = englishName + "_" + modulePath + "_" + dataSetId + "_" + sourceType;
        return evaluateInfoCache.get(key, true, () -> {
            Map<String, DataItemInfo> nameIdMap = getItemNameIdMap();
            DataItemInfo dataItemInfo = nameIdMap.get(englishName);
            if (dataItemInfo == null) {
                LOGGER.warn("已忽略未识别的参数：{}", englishName);
                return null;
            }

            EvaluationDataInfo dataInfo = evaluationDataInfoService.lambdaQuery()
                    .eq(EvaluationDataInfo::getDataItemId, dataItemInfo.getId())
                    .eq(EvaluationDataInfo::getModulePath, modulePath)
                    .eq(EvaluationDataInfo::getDataSetId, dataSetId)
                    .eq(EvaluationDataInfo::getSourceType, sourceType)
                    .one();
            if (dataInfo != null) {
                return dataInfo;
            }

            EvaluationDataInfo info = new EvaluationDataInfo();
            info.setDataItemId(dataItemInfo.getId());
            info.setName(dataItemInfo.getName());
            info.setDataSetId(dataSetId);
            info.setSourceType(sourceType);
            info.setModulePath(modulePath);
            evaluationDataInfoService.save(info);
            return info;
        });
    }


    private void createEvaluateData(List<EvaluationData> aEvaluationData,
                                    String aName, double aTime, String aValue, Integer aDataSetId) {
        double value;
        try {
            value = Double.parseDouble(aValue);
        } catch (NumberFormatException e) {
            log.error("不支持的数据类型: {}", aValue);
            return;
        }

        EvaluationDataInfo info = getOrCreateEvaluateInfoByName(aName, aDataSetId);
        if (info == null) {
            return;
        }

        EvaluationData evaluationData = new EvaluationData();
        evaluationData.setEvaluationDataId(info.getId());
        evaluationData.setData(value);
        evaluationData.setTime(aTime);
        aEvaluationData.add(evaluationData);
    }

    private EvaluationDataInfo getOrCreateEvaluateInfoByName(String name, Integer dataSetId) {
        String key = name + "_" + dataSetId + "_" + DataInfoSourceType.EXTERNAL;
        Map<String, DataItemInfo> nameIdMap = getItemNameIdMap();

        return evaluateInfoCache.get(key, true, () -> {
            Integer dataItemInfoId = null;
            DataItemInfo dataItemInfo = nameIdMap.get(name);
            if (dataItemInfo != null) {
                dataItemInfoId = dataItemInfo.getId();
            }

            EvaluationDataInfo dataInfo = evaluationDataInfoService.lambdaQuery()
                    .eq(EvaluationDataInfo::getDataSetId, dataSetId)
                    .eq(EvaluationDataInfo::getName, name)
                    .eq(EvaluationDataInfo::getSourceType, DataInfoSourceType.EXTERNAL)
                    .one();
            if (dataInfo != null) {
                return dataInfo;
            }

            EvaluationDataInfo info = new EvaluationDataInfo();
            info.setDataItemId(dataItemInfoId);
            info.setName(name);
            info.setDataSetId(dataSetId);
            info.setSourceType(DataInfoSourceType.EXTERNAL);
            evaluationDataInfoService.save(info);
            return info;
        });
    }

}
