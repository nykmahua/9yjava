package com.vire.code.evaluate.evaluatecalc;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReadConfig;
import cn.hutool.core.text.csv.CsvUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.evaluate.consts.OperatorType;
import com.vire.code.evaluate.consts.enums.DataItemTypeEnum;
import com.vire.code.evaluate.entity.dto.*;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.EvaluationFileDataMapper;
import com.vire.code.evaluate.service.IDataItemInfoService;
import com.vire.code.evaluate.service.IEvaluationDataService;
import com.vire.code.evaluate.service.IIndicatorSystemNodeService;
import com.vire.code.evaluate.utils.OperatorUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.BaseUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 树形计算中，叶子节点，使用算子计算数据
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 16:04
 */
public class LeafTreeNode extends CalcTreeNode {

    public static final Logger LOGGER = LoggerFactory.getLogger(LeafTreeNode.class);

    private static final Set<String> PERCENTAGE_INDICATOR_NAMES = new HashSet<>(Arrays.asList(
            "目标发现率",
            "打击命中率",
            "打击毁伤效果"
    ));

    List<EvaluationDataInfo> dataInfos;

    /**
     * itemId - [dataInfo] , dataINfo - [data]
     */
    private Map<Integer, List<EvaluationDataInfoDto>> dataInfoDtoListMap;

    /**
     * itemId - [data]
     */
    private Map<Integer, List<EvaluationData>> itemIdDataMap;

    /**
     * itemId - 数据项类型
     */
    private Map<Integer, DataItemTypeEnum> itemTypeMap = new HashMap<>();
    /**
     * itemId - variableName
     */
    Map<Integer, String> idNameMap = new HashMap<>();

    Map<Integer, Double> itemScore =  new HashMap<>();

    /**
     * 静态文件数据，itemId - [fileData]
     */
    private Map<Integer, List<EvaluationFileData>> fileDataListMap;
    /**
     * 静态数据, itemId - value
     */
    private Map<Integer, Double> itemIdStaticDataMap;

    private String indicatorFormula;

    private String indicatorScript;

    private final int type;

    private final SystemNodePropertiesDto nodePropertiesDto;

    @Override
    public double call(Integer recordId, Double weight, ArrayList<IndicatorEvaluationRecord> indicatorEvaluationRecords) {
        //准备数据
        prepareData();

        //整理数据，同一数据项的多组值计算为一组值
        generateItem2DataListMap();

        //计算自定义算子结果
        List<CallResult> resList = getCallResults();

        //保存 自定义算子 计算结果
        savaCustomOperatorResult(resList);


        // TODO: 逻辑不符合原先设计，有人发现不合理记得看Git提交记录
        //基础算子数据
        String operatorFormula = "list.avg(A)";
        String name = "A";
        List<Double> doubleList = resList.stream().map(CallResult::getValue).collect(Collectors.toList());
        HashMap<String, Object> map = new HashMap<>();
        map.put(name, doubleList);

//        //计算基础算子，在运算过程中某些情况可能返回默认的0值(如无数据)
//        double res = Formula.calc(operatorFormula, map);
//
//        //正负相关性
//        res = handleCorrelation(res);
//
//        //归一化
//        double normalized = normalize(res);

        double normalized = 100.0;
        if (BaseUtils.isNotEmpty(doubleList)) {
            normalized = doubleList.get(doubleList.size() - 1);
            if (PERCENTAGE_INDICATOR_NAMES.contains(nodeFullDto.getName())) {
                normalized *= 100;
            }
        }

        //生成指标评估结果
        IndicatorEvaluationRecord record = generateRecord(recordId, normalized, weight);
        if (BaseUtils.isNotEmpty(itemScore)) {
            String jsonString = JSON.toJSONString(itemScore);
            record.setScoreJson(jsonString);
            itemScore.clear();
        }
        indicatorEvaluationRecords.add(record);

        LOGGER.info("节点`{}`计算结果：{}", nodeFullDto.getName(), normalized);
        return normalized;
    }

    protected void verify() {
        IDataItemInfoService itemInfoService = ApplicationContext.getBean(IDataItemInfoService.class);
        Map<Integer, DataItemInfo> itemInfoMap = new HashMap<>(0);
        if (idNameMap.size() > 0) {
            itemInfoMap = CommonUtil.toMap(itemInfoService.listByIds(idNameMap.keySet()), DataItemInfo::getId);
        }
        //查询关联数据信息
        getEvaluationDataInfos();
        Map<Integer, List<EvaluationDataInfo>> map = dataInfos.stream().collect(Collectors.groupingBy(EvaluationDataInfo::getDataItemId));
        //数据项检查
        for (Integer itemId : idNameMap.keySet()) {
            DataItemInfo dataItemInfo = itemInfoMap.get(itemId);
            if (dataItemInfo == null) {
                LOGGER.error("找不到数据项：{}", itemId);
                throw new ServiceException("数据项缺失");
            }
            switch (dataItemInfo.getItemType()) {
                case DYNAMIC:
                    List<EvaluationDataInfo> dataInfo = map.get(itemId);
                    if (dataInfo == null) {
                        LOGGER.error("节点绑定的数据中，缺少数据项,配置项：{},节点名称：{},数据项id:{}", dataSetConfig, nodeFullDto.getName(), itemId);
                        throw new EeServiceException("节点(" + nodeFullDto.getName() + ")中，缺少变量(" + idNameMap.get(itemId) + ")对应数据项");
                    }
                    break;
                case STATIC:
                    List<EvaluationDataInfo> tmp = map.get(itemId);
                    if (tmp == null) {
                        EvaluationFileDataMapper fileDataMapper = ApplicationContext.getBean(EvaluationFileDataMapper.class);
                        Integer count = fileDataMapper.selectCount(Wrappers.<EvaluationFileData>lambdaQuery()
                                .eq(EvaluationFileData::getItemName, dataItemInfo.getName())
                                .eq(EvaluationFileData::getDataSetId, dataSetConfig.getDataSetId()));
                        if (count == 0) {
                            LOGGER.error("节点绑定的数据中，缺少数据项,配置项：{},节点名称：{},数据项id:{}", dataSetConfig, nodeFullDto.getName(), itemId);
                            throw new EeServiceException("节点(" + nodeFullDto.getName() + ")中，缺少变量(" + idNameMap.get(itemId) + ")对应数据项");
                        }
                    }
                    break;
            }
        }
    }

    /**
     * 数据项对应数据，同一数据项的多组值计算为一组值
     */
    private void generateItem2DataListMap() {
        itemIdDataMap = new HashMap<>(dataInfoDtoListMap.size());
        itemIdStaticDataMap = new HashMap<>();
        for (Map.Entry<Integer, List<EvaluationDataInfoDto>> entry : dataInfoDtoListMap.entrySet()) {
            // 同一数据项的多组值计算为一组值
            Integer itemId = entry.getKey();
            List<EvaluationDataInfoDto> list = entry.getValue();
            Map<Double, Double> timeValueMap = list.stream()
                    .flatMap(e -> e.getDataList().stream())
                    .collect(Collectors.groupingBy(EvaluationData::getTime,
                            Collectors.averagingDouble(EvaluationData::getData)));

            if (DataItemTypeEnum.STATIC.equals(itemTypeMap.get(itemId))) {
                timeValueMap.entrySet().stream()
                        .max(Map.Entry.comparingByKey())
                        .ifPresent(e -> itemIdStaticDataMap.put(itemId, e.getValue()));
                continue;
            }

            List<EvaluationData> avg = timeValueMap.entrySet().stream()
                    .map(e -> {
                        EvaluationData data = new EvaluationData();
                        data.setTime(e.getKey());
                        data.setData(e.getValue());
                        return data;
                    }).collect(Collectors.toList());

            itemIdDataMap.put(itemId, avg);
        }
        //计算文件数据
        for (Map.Entry<Integer, List<EvaluationFileData>> entry : fileDataListMap.entrySet()) {
            Integer itemId = entry.getKey();
            List<EvaluationFileData> list = entry.getValue();

            double avg = 0;
            for (EvaluationFileData fileData : list) {
                String fileContent = fileData.getFileContent();
                double avg2 = 0;
                switch (fileData.getFileType()) {
                    case CSV:
                        CsvData csvData = CsvUtil.getReader(new CsvReadConfig().setHeaderLineNo(0))
                                .readFromStr(fileContent);
                        avg2 = csvData.getRows().stream().mapToDouble(row -> {
                                    try {
                                        return Double.parseDouble(row.getByName(fileData.getItemName()));
                                    } catch (NumberFormatException e) {
                                        return 0;
                                    }
                                }).average()
                                .orElse(0);
                    default:
                        break;
                }
                avg = (avg + avg2) / 2;
            }
            itemIdStaticDataMap.put(itemId, avg);
        }
    }

    private List<CallResult> getCallResults() {
        //按时间对齐数据
        int sum = itemIdDataMap.values().stream().mapToInt(List::size).sum();
        Map<Double, Map<String, Object>> timeDataMap = new HashMap<>(sum);
        itemIdDataMap.forEach((k, v) -> {
            v.forEach(ed -> {
                Map<String, Object> map = timeDataMap.getOrDefault(ed.getTime(), new HashMap<>());
                map.put(idNameMap.get(k), ed.getData());
                timeDataMap.put(ed.getTime(), map);
            });
        });

        itemIdDataMap.forEach((k, v) -> {
            v.forEach(ed -> {
                Double score = itemScore.getOrDefault(k, 100D);
                if (ed.getData() < score) {
                    itemScore.put(k, ed.getData());
                }
            });
        });

        //如果没有动态数据，给一个默认的0时刻数据
        if (timeDataMap.isEmpty()) {
            timeDataMap.put(0D, new HashMap<>());
        }

        //为每一个时间添加静态数据
        for (Map<String, Object> map : timeDataMap.values()) {
            itemIdStaticDataMap.forEach((k, v) -> {
                map.put(idNameMap.get(k), v);
            });
        }

        //------释放数据-------
        dataInfoDtoListMap = null;
        itemIdDataMap = null;

        Double min;
        Double max;
        if (nodePropertiesDto.getMin() != null) {
            min = nodePropertiesDto.getMin().doubleValue();
        } else {
            min = null;
        }
        if (nodePropertiesDto.getMax() != null) {
            max = nodePropertiesDto.getMax().doubleValue();
        } else {
            max = null;
        }

        Set<String> requiredVariables = new HashSet<>(idNameMap.values());
        List<Map.Entry<Double, Map<String, Object>>> alignedEntryList = timeDataMap.entrySet().stream()
                .filter(entry -> entry.getValue().keySet().containsAll(requiredVariables))
                .collect(Collectors.toList());
        if (alignedEntryList.isEmpty()) {
            throw new EeServiceException("节点(" + nodeFullDto.getName() + ")没有参数完整的可计算数据，请检查数据项时间是否一致");
        }

        // 数据清洗，按数据范围筛选数据
        List<Map.Entry<Double, Map<String, Object>>> entryList = alignedEntryList.stream()
                .filter(entry -> {
                    boolean isInvalid = entry.getValue().values().stream().anyMatch(e -> {
                        if (e instanceof Double) {
                            double v = (Double) e;
                            return (min != null && v < min) || (max != null && v > max);
                        }
                        //其他格式数据，不需要
                        return true;
                    });
                    return !isInvalid;
                })
                //按时间排序
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toList());

        //执行自定义算子
        List<CallResult> resList = new ArrayList<>(entryList.size());

        if (type == OperatorType.CUSTOM) {
            entryList.forEach(entry -> {
                double res = Formula.calc(indicatorFormula, entry.getValue());
                CallResult result = new CallResult(entry.getKey(), res);
                resList.add(result);
            });
        } else if (type == OperatorType.BASIC) {
            entryList.forEach(entry -> {
                entry.getValue().forEach((k, v) -> {
                    double res = (Double) v;
                    CallResult result = new CallResult(entry.getKey(), res);
                    resList.add(result);
                });
            });
        } else if (type == OperatorType.SCRIPT) {
            List<Map<String, Object>> dataList = entryList.stream()
                    .map(Map.Entry::getValue)
                    .collect(Collectors.toList());
            List<Double> results = Formula.calcPythonList(indicatorScript, dataList);
            for (int i = 0; i < entryList.size(); i++) {
                resList.add(new CallResult(entryList.get(i).getKey(), results.get(i)));
            }
        }

        return resList;
    }

    /**
     * 处理正负相关性
     */
    private double handleCorrelation(double res) {
        Integer correlation = nodePropertiesDto.getCorrelation();
        if (Objects.equals(correlation, 0)) {
            //正相关，原样返回
            return res;
        } else if (Objects.equals(correlation, 1)) {
            //负相关，返回倒数
            return 1 / res;
        }
        //无参数不处理
        return res;
    }

    /**
     * 指标值归一化
     */
    private double normalize(double ori) {
        //直接取0-1之间的数据，超出后截断
        return ori;
//        return Math.min(Math.max(0, ori), 1);
//        double min = nodePropertiesDto.getMin().doubleValue();
//        double max = nodePropertiesDto.getMax().doubleValue();
//
//        //TODO 将变量按公式计算出值的最大最小值，存在问题
//        Map<String, Object> minMap = generateVariablesMap(min);
//        double minCalc = Formula.calc(indicatorFormula, minMap);
//        Map<String, Object> maxMap = generateVariablesMap(max);
//        double maxCalc = Formula.calc(indicatorFormula, maxMap);
//        if (ori > maxCalc) {
//            ori = maxCalc;
//        }
//        if (ori < minCalc) {
//            ori = minCalc;
//        }
//        // 归一化
//        return (ori - minCalc) / (maxCalc - minCalc);
    }

    private Map<String, Object> generateVariablesMap(double value) {
        return idNameMap.values().stream()
                .collect(Collectors.toMap(name -> name, name -> value));
    }

    /**
     * 保存自定义算子计算结果
     *
     * @param resList 计算结果
     */
    private void savaCustomOperatorResult(List<CallResult> resList) {
        //TODO 保存 自定义算子 计算结果，界面没有相应展示未知
//        EvaluationDataInfo evaluationDataInfo = new EvaluationDataInfo();
//        evaluationDataInfo.setDataSetId(dataSetConfig.getDataSetId());
//        evaluationDataInfo.setDataItemId();
//        //TODO 组件id和名称,需要查询评估数据信息表
//        evaluationDataInfo.setModuleId(0);
//        evaluationDataInfo.setName("");
//        IEvaluationDataInfoService dataInfoService = Application.getBean(IEvaluationDataInfoService.class);
//        dataInfoService.save(evaluationDataInfo);
//
//        //批量保存结果
//        IEvaluationDataService dataService = Application.getBean(IEvaluationDataService.class);
//        List<EvaluationData> dataList = resList.stream()
//                .map(e -> {
//                    EvaluationData data = new EvaluationData();
//                    data.setEvaluationDataId(evaluationDataInfo.getId());
//                    data.setTime(e.getTime());
//                    data.setData(e.getValue());
//                    return data;
//                })
//                .collect(Collectors.toList());
//        dataService.saveBatch(dataList);
    }

    /**
     * 查询数据
     */
    private void prepareData() {
        //从节点查询关联的数据信息
        getEvaluationDataInfos();
        //整理评估数据信息id
        List<Integer> infoIds = dataInfos.stream().map(EvaluationDataInfo::getId).collect(Collectors.toList());

        //查询评估数据
        IEvaluationDataService dataService = ApplicationContext.getBean(IEvaluationDataService.class);
        List<EvaluationData> list = dataService.listByInfoIds(infoIds);

        //dataInfoId-[data]
        Map<Integer, List<EvaluationData>> map = list.stream()
                .collect(Collectors.groupingBy(EvaluationData::getEvaluationDataId));

        //itemId-[dataInfoId] 格式整理
        dataInfoDtoListMap = dataInfos.stream().map(e -> {
            EvaluationDataInfoDto dataInfoDto = BeanUtil.copyProperties(e, EvaluationDataInfoDto.class);
            List<EvaluationData> dataList = map.getOrDefault(e.getId(), new ArrayList<>());
            dataInfoDto.setDataList(dataList);
            return dataInfoDto;
        }).collect(Collectors.groupingBy(EvaluationDataInfoDto::getDataItemId));

        //查询文件数据
        fileDataListMap = new HashMap<>();
        IDataItemInfoService itemInfoService = ApplicationContext.getBean(IDataItemInfoService.class);
        if (idNameMap.size() > 0) {
            List<DataItemInfo> dataItemInfos = itemInfoService.listByIds(idNameMap.keySet());
            itemTypeMap = dataItemInfos.stream().collect(Collectors.toMap(
                    DataItemInfo::getId, DataItemInfo::getItemType));
            if (dataItemInfos.size() > 0) {
                List<String> names = dataItemInfos.stream().map(DataItemInfo::getName).collect(Collectors.toList());
                EvaluationFileDataMapper fileDataMapper = ApplicationContext.getBean(EvaluationFileDataMapper.class);
                List<EvaluationFileData> fileData = fileDataMapper.selectList(Wrappers.<EvaluationFileData>lambdaQuery()
                        .in(EvaluationFileData::getItemName, names)
                        .eq(EvaluationFileData::getDataSetId, dataSetConfig.getDataSetId()));
                fileDataListMap = fileData.stream().collect(Collectors.groupingBy(e -> {
                    for (DataItemInfo info : dataItemInfos) {
                        if (info.getName().equals(e.getItemName())) {
                            return info.getId();
                        }
                    }
                    //根据名称查询出来的数据，一定能够找到
                    throw new ServiceException("程序异常");
                }));
            }
        }

    }

    /**
     * 从节点查询关联的数据信息
     */
    private void getEvaluationDataInfos() {
        if (dataInfos != null) {
            return;
        }
        IIndicatorSystemNodeService nodeService = ApplicationContext.getBean(IIndicatorSystemNodeService.class);
        dataInfos = nodeService.getNodeRelatedDataInfos(nodeFullDto.getId(), dataSetConfig.getId())
                .stream()
                .filter(e -> {
                    Integer dataItemId = e.getDataItemId();
                    return StringUtils.isNotEmpty(idNameMap.get(dataItemId));
                }).collect(Collectors.toList());
    }

    /**
     * 构造函数
     */
    public LeafTreeNode(IndicatorSystemNodeFullDto dto, IndicatorSystemDataSetConfig dataSetConfig) {
        super(dto, dataSetConfig);

        //最大最小值
        SystemNodePropertiesDto propertiesDto = nodeFullDto.getPropertiesDto();
        if (propertiesDto == null) {
            throw new EeServiceException("节点" + nodeFullDto.getName() + "无指标属性");
        }

        nodePropertiesDto = propertiesDto;

        //查询自定义算子信息找到关联的数据
        OperatorInfoDto operatorInfoDto = nodeFullDto.getIndicatorInfoDto().getIndicatorOperatorDto();
        if (operatorInfoDto == null) {
            throw new EeServiceException("指标【" + nodeFullDto.getName() + "】没有指标算子");
        }

        type = operatorInfoDto.getType();

        Map<String, Object> customOperatorMap = operatorInfoDto.getData();
        if (type == OperatorType.CUSTOM) {
            idNameMap = OperatorUtil.getIdNameMap(customOperatorMap);
            indicatorFormula = OperatorUtil.getFormula(customOperatorMap);
        } else if (type == OperatorType.SCRIPT || type == OperatorType.BASIC) {
            if (type == OperatorType.SCRIPT) {
                indicatorScript = OperatorUtil.getScript(customOperatorMap);
            } else {
                indicatorFormula = OperatorUtil.getFormula(customOperatorMap);
            }
            IndicatorInfoDto indicatorInfoDto = dto.getIndicatorInfoDto();
            IndicatorInfo.DataBinding dataBinding = indicatorInfoDto.getDataBinding();
            if (dataBinding != null) {
                List<IndicatorInfo.DataBinding.Binding> bindings = dataBinding.getBindings();
                if (bindings != null) {
                    idNameMap = bindings.stream().collect(Collectors.
                            toMap(IndicatorInfo.DataBinding.Binding::getDataItemId,
                                    IndicatorInfo.DataBinding.Binding::getArgName));
                }
            }
        }
    }

    /**
     * 计算结果
     */
    public static class CallResult {
        private double time;
        private double value;

        public CallResult(double time, double value) {
            this.time = time;
            this.value = value;
        }

        public double getTime() {
            return time;
        }

        public CallResult setTime(double time) {
            this.time = time;
            return this;
        }

        public double getValue() {
            return value;
        }

        public CallResult setValue(double value) {
            this.value = value;
            return this;
        }
    }
}
