package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.entity.form.PageQuery;
import com.vire.code.evaluate.entity.convert.IOriginDataSetConvert;
import com.vire.code.evaluate.entity.excel.EvaluateDataImport;
import com.vire.code.evaluate.entity.form.OriginDataSetConvertRequest;
import com.vire.code.evaluate.entity.form.OriginDataSetCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataSetModifyRequest;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.OriginDataSetTableVo;
import com.vire.code.evaluate.entity.vo.OriginDataSetVo;
import com.vire.code.evaluate.mapper.ConverterMapper;
import com.vire.code.evaluate.mapper.OriginDataInfoMapper;
import com.vire.code.evaluate.mapper.OriginDataMapper;
import com.vire.code.evaluate.mapper.OriginDataSetMapper;
import com.vire.code.evaluate.service.IDataSetInfoService;
import com.vire.code.evaluate.service.IOriginDataService;
import com.vire.code.evaluate.service.IOriginDataSetService;
import com.vire.code.evaluate.utils.PythonUtil;
import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * <p>
 * 原始数据集服务实现类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@Service
public class OriginDataSetServiceImpl extends ServiceImpl<OriginDataSetMapper, OriginDataSet> implements IOriginDataSetService {

    // CONVERTERS
    private final IOriginDataSetConvert originDataSetConvert;

    // MAPPERS
    private final OriginDataInfoMapper originDataInfoMapper;
    private final OriginDataMapper originDataMapper;
    private final ConverterMapper converterMapper;

    // SERVICES
    private final IOriginDataService originDataService;
    private final IDataSetInfoService dataSetInfoService;

    // 优先使用构造器注入
    public OriginDataSetServiceImpl(IOriginDataSetConvert originDataSetConvert,
                                    OriginDataInfoMapper originDataInfoMapper,
                                    OriginDataMapper originDataMapper,
                                    ConverterMapper converterMapper,
                                    IOriginDataService originDataService,
                                    IDataSetInfoService dataSetInfoService) {
        this.originDataSetConvert = originDataSetConvert;
        this.originDataInfoMapper = originDataInfoMapper;
        this.originDataMapper = originDataMapper;
        this.converterMapper = converterMapper;
        this.originDataService = originDataService;
        this.dataSetInfoService = dataSetInfoService;
    }

    @Override
    public List<OriginDataSetVo> getList() {
        LambdaQueryWrapper<OriginDataSet> query = Wrappers.<OriginDataSet>lambdaQuery();

        List<OriginDataSet> originDataSetList = baseMapper.selectList(query);
        List<OriginDataSetVo> originDataSetVoList = originDataSetList.stream()
                .map(e -> originDataSetConvert.toVo(e))
                .collect(Collectors.toList());

        return originDataSetVoList;
    }

    @Override
    public OriginDataSetVo getById(Long id) {
        OriginDataSet originDataSet = baseMapper.selectById(id);
        if (originDataSet == null) {
            throw new ServiceException("原始数据集不存在");
        }

        OriginDataSetVo originDataSetVo = originDataSetConvert.toVo(originDataSet);
        return originDataSetVo;
    }

    // TODO: 列过多时查询慢，待优化
    @Override
    public OriginDataSetTableVo getData(Long id, PageQuery pageQuery) {
        List<TableHeader> headers = getHeaders(id);
        List<String> headerNames = headers.stream()
                .map(TableHeader::getName).collect(Collectors.toList());

        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<List<String>> rows = Collections.synchronizedList(
                new ArrayList<>(Collections.nCopies(headers.size(), null))
        );
        AtomicLong total = new AtomicLong();
        try {
            List<CompletableFuture<?>> futures = new ArrayList<>();
            for (int i = 0; i < headers.size(); i++) {
                int finalI = i;
                CompletableFuture<?> future = CompletableFuture.runAsync(() -> {
                    TableHeader tableHeader = headers.get(finalI);
                    Long dataInfoId = tableHeader.getId();
                    TableRow row = getRow(id, dataInfoId, pageQuery);
                    rows.set(finalI, row.getValues());
                    if (row.getTotal() > total.get()) {
                        total.set(row.getTotal());
                    }
                }, executor);
                futures.add(future);
            }
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } finally {
            executor.shutdown();
        }

        OriginDataSetTableVo originDataSetTableVo = new OriginDataSetTableVo();
        originDataSetTableVo.setHeaders(headerNames);
        originDataSetTableVo.setValues(rows);
        originDataSetTableVo.setTotal(total.get());

        return originDataSetTableVo;
    }

    @AllArgsConstructor
    @Data
    private static class TableHeader {
        private Long id;
        private String name;
    }

    private List<TableHeader> getHeaders(Long id) {
        LambdaQueryWrapper<OriginDataInfo> dataInfoQuery = Wrappers.<OriginDataInfo>lambdaQuery()
                .eq(OriginDataInfo::getDataSetId, id)
                .orderByAsc(OriginDataInfo::getId);
        List<OriginDataInfo> dataInfoList = originDataInfoMapper.selectList(dataInfoQuery);
        List<TableHeader> headers = new ArrayList<>();
        for (OriginDataInfo originDataInfo : dataInfoList) {
            headers.add(new TableHeader(originDataInfo.getId(), originDataInfo.getName()));
        }
        return headers;
    }

    private String[] getHeaderNames(Long id) {
        List<TableHeader> headers = getHeaders(id);
        String[] headerNames = new String[headers.size()];
        for (int i = 0; i < headers.size(); i++) {
            headerNames[i] = headers.get(i).getName();
        }
        return headerNames;
    }

    @AllArgsConstructor
    @Data
    private static class TableRow {
        private long total;
        private List<String> values;
    }

    private TableRow getRow(Long dataSetId, Long dataInfoId, PageQuery pageQuery) {
        LambdaQueryWrapper<OriginData> dataQuery = Wrappers.<OriginData>lambdaQuery()
                .select(OriginData::getId, OriginData::getValue)
                .eq(OriginData::getDataInfoId, dataInfoId)
                .eq(OriginData::getDataSetId, dataSetId)
                .orderByAsc(OriginData::getId);
        Page<OriginData> originData = originDataMapper.selectPage(pageQuery.page(), dataQuery);

        List<String> cols = new ArrayList<>();
        for (OriginData originDatum : originData.getRecords()) {
            cols.add(originDatum.getValue());
        }

        long total = originData.getTotal();
        return new TableRow(total, cols);
    }

    @Override
    public Long create(OriginDataSetCreateRequest request) {
        OriginDataSet originDataSet = originDataSetConvert.toEntity(request);
        baseMapper.insert(originDataSet);
        return originDataSet.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<Long> importDataSet(InputStream is, String originFileName, String dataSetName) throws IOException {
        if (!StringUtils.endsWith(originFileName, ".csv")) {
            throw new ServiceException("仅支持导入csv格式数据");
        }

        CSVParser parser = CSVFormat.DEFAULT.parse(new InputStreamReader(is));
        Iterator<CSVRecord> it = parser.iterator();

        boolean dynamic = false;
        CSVRecord firstDataRow = null;
        CSVRecord fixedHeader = null;
        List<CSVRecord> dynamicHeaders = new ArrayList<>();
        while (it.hasNext()) {
            CSVRecord nextRow = it.next();
            String firstCol = nextRow.get(0);
            if (StringUtils.startsWith(firstCol, "!")) {
                dynamic = true;
                dynamicHeaders.add(nextRow);
            } else {
                if (dynamic) {
                    firstDataRow = nextRow;
                } else {
                    fixedHeader = nextRow;
                }
            }
            // 如果是固定表头，第一行为表头，直接break
            // 如果是动态表头，以!开头的为表头，否则break
            if (!dynamic || !firstCol.startsWith("!")) {
                break;
            }
        }

        List<Long> ids = new ArrayList<>();
        if (dynamic) {
            handleDynamicHeaderData(it, dynamicHeaders, firstDataRow, dataSetName);
        } else {
            assert fixedHeader != null;
            Long id = handleStaticHeaderData(it, fixedHeader, dataSetName);
            ids.add(id);
        }

        return ids;
    }

    // TODO: 需要解决大量数据写入，存储，查询问题，异步任务？
    private void handleDynamicHeaderData(Iterator<CSVRecord> it, List<CSVRecord> headerRows, CSVRecord firstDataRow, String dataSetName) {
        Map<String, Map<Integer, String>> headerIndexMaps = buildHeaderIndexMap(headerRows);

        Map<String, Map<String, Long>> dataInfoIdMaps = new HashMap<>();
        Map<String, Long> datasetIdMap = new HashMap<>();
        Set<String> types = headerIndexMaps.keySet();
        for (String type : types) {
            // 数据集
            OriginDataSetCreateRequest originDataSetCreateRequest = new OriginDataSetCreateRequest();
            originDataSetCreateRequest.setName(dataSetName + "_" + type);
            Long dataSetId = create(originDataSetCreateRequest);
            datasetIdMap.put(type, dataSetId);

            // 数据集字段
            Map<Integer, String> headerMap = headerIndexMaps.get(type);
            if (headerMap != null) {
                Map<String, Long> dataInfoIdMap = batchCreateDataInfo(headerMap.values(), dataSetId);
                dataInfoIdMaps.put(type, dataInfoIdMap);
            }
        }

        List<OriginData> originDataList = new ArrayList<>();
        CSVRecord row = firstDataRow;
        do {
            if (row == null) {
                row = it.next();
            }

            int idx = 0;
            String type = row.get(1);

            Long datasetId = datasetIdMap.get(type);
            if (datasetId == null) {
                continue;
            }

            Map<String, Long> dataInfoIdMap = dataInfoIdMaps.get(type);
            if (dataInfoIdMap == null) {
                continue;
            }

            Map<Integer, String> headerIndexMap = headerIndexMaps.get(type);
            if (headerIndexMap == null) {
                continue;
            }

            for (String col : row) {
                if (StringUtils.isBlank(col)) {
                    idx++;
                    continue;
                }

                String header = headerIndexMap.get(idx);
                if (header == null) {
                    idx++;
                    continue;
                }

                Long dataInfoId = dataInfoIdMap.get(header);
                if (dataInfoId == null) {
                    idx++;
                    continue;
                }

                OriginData originData = new OriginData();
                originData.setValue(col);
                originData.setDataInfoId(dataInfoId);
                originData.setDataSetId(datasetId);
                originDataList.add(originData);

                if (originDataList.size() % 1000 == 0) {
                    saveData(originDataList);
                    originDataList.clear();
                }

                idx++;
            }

            row = null;
        } while (it.hasNext());

        if (!originDataList.isEmpty()) {
            saveData(originDataList);
        }
    }

    private Map<String, Map<Integer, String>> buildHeaderIndexMap(List<CSVRecord> headerRows) {
        Map<String, Map<Integer, String>> headerIndex = new HashMap<>();

        for (CSVRecord header : headerRows) {
            String firstCol = header.get(0);
            String[] colSplits = firstCol.split(" ");
            String type = null;
            if (colSplits.length > 1) {
                type = colSplits[1];
            }
            if (type == null) {
                continue;
            }

            Map<Integer, String> headerMap = new HashMap<>();
            int idx = 0;
            for (String col : header) {
                if (idx == 0) {
                    idx++;
                    continue;
                }

                int arrowIdx = col.indexOf("<");
                if (arrowIdx != -1) {
                    col = col.substring(0, arrowIdx);
                }

                headerMap.put(idx - 1, col);
                idx++;
            }

            headerIndex.put(type, headerMap);
        }

        return headerIndex;
    }

    private Long handleStaticHeaderData(Iterator<CSVRecord> it, CSVRecord headerRow, String dataSetName) {
        OriginDataSetCreateRequest originDataSetCreateRequest = new OriginDataSetCreateRequest();
        originDataSetCreateRequest.setName(dataSetName);
        Long dataSetId = create(originDataSetCreateRequest);

        List<String> headers = new ArrayList<>();
        Map<Integer, String> indexHeaderMap = new HashMap<>();

        String firstCol = headerRow.get(0);
        if (!StringUtils.equalsIgnoreCase(firstCol, "time")) {
            throw new ServiceException("第一列列名必须为time");
        }

        int index = 0;
        for (String col : headerRow) {
            headers.add(col);
            indexHeaderMap.put(index, col);
            index++;
        }
        Map<String, Long> dataInfoMap = batchCreateDataInfo(headers, dataSetId);

        List<OriginData> originDataList = new ArrayList<>();
        while (it.hasNext()) {
            CSVRecord row = it.next();
            int idx = 0;
            for (String col : row) {
                String header = indexHeaderMap.get(idx);
                Long dataInfoId = dataInfoMap.get(header);

                OriginData originData = new OriginData();
                originData.setValue(col);
                originData.setDataInfoId(dataInfoId);
                originData.setDataSetId(dataSetId);
                originDataList.add(originData);

                idx++;
            }
        }

        saveData(originDataList);

        return dataSetId;
    }

    private Map<String, Long> batchCreateDataInfo(Collection<String> names, Long dataSetId) {
        Map<String, Long> map = new HashMap<>();
        for (String name : names) {
            OriginDataInfo originDataInfo = new OriginDataInfo();
            originDataInfo.setName(name);
            originDataInfo.setDataSetId(dataSetId);
            originDataInfoMapper.insert(originDataInfo);
            map.put(name, originDataInfo.getId());
        }
        return map;
    }

    private void saveData(List<OriginData> data) {
        originDataService.saveBatch(data);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer convert(OriginDataSetConvertRequest request) {
        Long converterId = request.getConverterId();
        String newDataSetName = request.getNewDataSetName();

        Converter converter = converterMapper.selectById(converterId);
        if (converter == null) {
            throw new ServiceException("转换器不存在");
        }

        String script = converter.getScript();
        if (StringUtils.isBlank(script)) {
            throw new ServiceException("脚本不可为空");
        }

        // 转换
        List<Long> originDataSetIds = request.getOriginDataSetIds();
        Table convertedTable = convert(originDataSetIds, script);

        // 创建评估数据集
        DataSetInfo evaluationDataSet = dataSetInfoService.getOne(Wrappers.<DataSetInfo>lambdaQuery().
                eq(DataSetInfo::getName, newDataSetName));
        if (evaluationDataSet != null) {
            dataSetInfoService.remove(evaluationDataSet.getId());
        }
        Integer dataSetId = saveEvaluationDataSet(convertedTable, newDataSetName);

        return dataSetId;
    }

    @Data
    @AllArgsConstructor
    private static class Table {
        private List<String> headers;
        private List<List<String>> values;
    }

    @Data
    @AllArgsConstructor
    private static class ArrayTable {
        private String[] headers;
        private String[][] values;
    }

    private Table convert(List<Long> originDataSetIds, String script) {
        ArrayTable[] tables = new ArrayTable[originDataSetIds.size()];

        for (int i = 0; i < originDataSetIds.size(); i++) {
            Long id = originDataSetIds.get(i);
            String[] headerNames = getHeaderNames(id);
            String[][] dataBatches = getAllData(headerNames, id);
            if (dataBatches.length == 0) {
                continue;
            }
            tables[i] = new ArrayTable(headerNames, dataBatches);
        }

        List<JsonNode> nodes = PythonUtil.execute(script, tables);
        List<String> convertedHeaders = new ArrayList<>();
        if (!nodes.isEmpty()) {
            JsonNode node = nodes.get(0);
            if (node.isArray()) {
                for (JsonNode nameNode : node) {
                    convertedHeaders.add(nameNode.asText());
                }
            }
        }
        List<List<String>> convertedValues = new ArrayList<>();
        if (nodes.size() > 1) {
            JsonNode node = nodes.get(1);
            if (node.isArray()) {
                for (JsonNode row : node) {
                    List<String> values = new ArrayList<>();
                    if (row.isArray()) {
                        for (JsonNode value : row) {
                            values.add(value.asText());
                        }
                    }
                    convertedValues.add(values);
                }
            }
        }

        return new Table(convertedHeaders, convertedValues);
    }

    private Integer saveEvaluationDataSet(Table table, String dataSetName) {
        List<String> headers = table.getHeaders();
        List<List<String>> values = table.getValues();

        List<EvaluateDataImport> evaluateData = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            List<String> row = values.get(i);
            double time = 0;
            if (!row.isEmpty()) {
                try {
                    time = Double.parseDouble(row.get(0));
                } catch (NumberFormatException e) {
                    throw new ServiceException("第一列必须为时间");
                }
            }
            for (int j = 1; j < row.size(); j++) {
                String header = headers.get(j);
                String valueStr = row.get(j);
                double value = 0;
                if (StringUtils.isNotBlank(valueStr)) {
                    try {
                        value = Double.parseDouble(valueStr);
                    } catch (NumberFormatException e) {
                        throw new ServiceException("数据项：" + header + "，值：" + valueStr + "：评估数据必须为数值类型");
                    }
                }
                EvaluateDataImport datum = new EvaluateDataImport();
                datum.setTime(time);
                datum.setDataItemName(header);
                datum.setValue(value);
                evaluateData.add(datum);
            }
        }
        return dataSetInfoService.importDataset(evaluateData, dataSetName);
    }

    private String[][] getAllData(String[] headers, long dataSetId) {
        LambdaQueryWrapper<OriginData> dataQuery = Wrappers.<OriginData>lambdaQuery()
                .eq(OriginData::getDataSetId, dataSetId)
                .orderByAsc(OriginData::getId);
        List<OriginData> originData = originDataMapper.selectList(dataQuery);
        if (originData.isEmpty()) {
            return new String[0][0];
        }

        int dataSize = originData.size();
        int rowSize = headers.length;
        String[][] rows = new String[dataSize / rowSize][rowSize];
        for (int i = 0; i < originData.size(); i++) {
            int rowIndex = i / rowSize;
            int columnIndex = i % rowSize;
            rows[rowIndex][columnIndex] = originData.get(i).getValue();
        }

        return rows;
    }

    @Override
    public void modify(Long id, OriginDataSetModifyRequest request) {
        requireExists(id);
        OriginDataSet originDataSet = originDataSetConvert.toEntity(request);
        originDataSet.setId(id);
        baseMapper.updateById(originDataSet);
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<OriginDataSet> query = Wrappers.<OriginDataSet>lambdaQuery()
                .eq(OriginDataSet::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("原始数据集不存在");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void remove(Long id) {
        originDataInfoMapper.delete(Wrappers.<OriginDataInfo>lambdaQuery().eq(OriginDataInfo::getDataSetId, id));
        originDataMapper.delete(Wrappers.<OriginData>lambdaQuery().eq(OriginData::getDataSetId, id));
        baseMapper.deleteById(id);
    }

}
