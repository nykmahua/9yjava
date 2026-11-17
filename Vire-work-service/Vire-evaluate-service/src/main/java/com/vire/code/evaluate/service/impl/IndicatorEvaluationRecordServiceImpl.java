package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReadConfig;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.evaluate.config.ConfigValue;
import com.vire.code.evaluate.consts.Constants;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.consts.enums.DataItemTypeEnum;
import com.vire.code.evaluate.consts.enums.IndicatorEvaluateResultLevelEnum;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.EvaluationDataListVo;
import com.vire.code.evaluate.entity.vo.EvaluationRecordVo;
import com.vire.code.evaluate.entity.vo.IndicatorEvaluationRecordVo;
import com.vire.code.evaluate.entity.vo.TreeNode;
import com.vire.code.evaluate.entity.xml.IndicatorEvaluationRecordAllExport;
import com.vire.code.evaluate.entity.xml.IndicatorEvaluationRecordExport;
import com.vire.code.evaluate.entity.xml.IndicatorInfoExport;
import com.vire.code.evaluate.entity.xml.OperatorInfoExport;
import com.vire.code.evaluate.evaluatecalc.Formula;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.DataItemInfoMapper;
import com.vire.code.evaluate.mapper.EvaluationFileDataMapper;
import com.vire.code.evaluate.mapper.IndicatorEvaluationRecordMapper;
import com.vire.code.evaluate.service.*;
import com.vire.code.evaluate.utils.TreeNodeUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.BaseUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 指标数据项计算结果 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IndicatorEvaluationRecordServiceImpl extends ServiceImpl<IndicatorEvaluationRecordMapper, IndicatorEvaluationRecord> implements IIndicatorEvaluationRecordService {

    @Autowired
    private ConfigValue configValue;
    @Autowired
    private IIndicatorSystemNodeService nodeService;
    @Autowired
    private IEvaluationDataService dataService;
    @Autowired
    private IIndicatorSystemDataSetConfigService configService;
    @Autowired
    private IEvaluationRecordService recordService;
    @Autowired
    private DataItemInfoMapper dataItemInfoMapper;
    @Autowired
    private EvaluationFileDataMapper fileDataMapper;
    @Autowired
    private IIndicatorInfoService iIndicatorInfoService;

    @Autowired
    private IOperatorInfoService operatorInfoService;
    @Autowired
    private IWeightAllocationService weightAllocationService;

    @Autowired
    private IDataItemInfoService dataItemInfoService;
    @Autowired
    private IDataSetInfoService dataSetInfoService;

    @Autowired
    private TrainingEvaluationAccess trainingEvaluationAccess;

    @Override
    public List<TreeNode<IndicatorEvaluationRecordVo>> treeByRecordId(Integer recordId, String level, Integer resultLevel, String key) {
        List<IndicatorEvaluationRecordVo> records = listByRecordId(recordId, level, resultLevel, key);
        //转换树结构
        return TreeNodeUtil.toTree(records,
                IndicatorEvaluationRecordVo::getIndicatorNodeId, IndicatorEvaluationRecordVo::getParentIndicatorNodeId);
    }

    @Override
    public void exportXml(Integer recordId, HttpServletResponse response) {
        trainingEvaluationAccess.requireResultAccess(recordId);
        EvaluationRecord evaluationRecord = recordService.getById(recordId);
        if (Objects.isNull(evaluationRecord)) {
            throw new ServiceException("未找到指定记录");
        }
        IndicatorSystemDataSetConfig config = configService.getById(evaluationRecord.getConfigId());
        if (Objects.isNull(config)) {
            throw new ServiceException("未找到对应任务");
        }
        List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes = treeByRecordId(recordId, null, null, null);
        if (CollectionUtil.isEmpty(treeNodes)) {
            throw new ServiceException("当前记录无结果");
        }

        Integer dataSetId = config.getDataSetId();
        DataSetInfo datasetInfo = dataSetInfoService.getById(dataSetId);

        List<IndicatorEvaluationRecordExport> indicatorEvaluationRecordExports = new ArrayList<>();
        List<IndicatorInfoExport> indicatorInfoExports = new ArrayList<>();
        List<OperatorInfoExport> operatorInfoExports = new ArrayList<>();
        constructExportData(treeNodes, indicatorEvaluationRecordExports, indicatorInfoExports, operatorInfoExports);
        String xmlContent = outputXml(datasetInfo, indicatorEvaluationRecordExports, indicatorInfoExports, operatorInfoExports);
        try {
            CommonUtil.setHeaderFileName(response, System.currentTimeMillis() + ".xml");
            IoUtil.copy(new ByteArrayInputStream(xmlContent.getBytes()), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("文件导出异常", e);
            throw new ServiceException("文件导出异常");
        }
    }

    /**
     * 将Bean对象转换为xml
     * @param indicatorEvaluationRecordExports
     * @param indicatorInfoExports
     * @param operatorInfoExports
     * @return
     */
    private String outputXml(DataSetInfo datasetInfo,
                             List<IndicatorEvaluationRecordExport> indicatorEvaluationRecordExports,
                             List<IndicatorInfoExport> indicatorInfoExports,
                             List<OperatorInfoExport> operatorInfoExports) {
        IndicatorEvaluationRecordAllExport indicatorEvaluationRecordAllExport = new IndicatorEvaluationRecordAllExport();
        indicatorEvaluationRecordAllExport.setTaskName(datasetInfo.getTaskName());
        indicatorEvaluationRecordAllExport.setRecord(indicatorEvaluationRecordExports.get(0));
        indicatorEvaluationRecordAllExport.setIndicators(indicatorInfoExports);
        indicatorEvaluationRecordAllExport.setOperators(operatorInfoExports);

        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(IndicatorEvaluationRecordAllExport.class);
            Marshaller marshaller = jaxbContext.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            StringWriter stringWriter = new StringWriter();
            marshaller.marshal(indicatorEvaluationRecordAllExport, stringWriter);
            return stringWriter.toString();
        } catch (Exception exception) {
            log.error("转换xml发生异常", exception);
            throw new ServiceException("转换xml格式异常");
        }
    }

    /**
     * 构建指标结果导出数据
     *
     * @param treeNodes
     * @param indicatorEvaluationRecordExports
     * @param indicatorInfoExports
     * @param operatorInfoExports
     */
    private void constructExportData(List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes,
                                     List<IndicatorEvaluationRecordExport> indicatorEvaluationRecordExports, List<IndicatorInfoExport> indicatorInfoExports, List<OperatorInfoExport> operatorInfoExports) {

        // 获取所有的
        Set<Integer> indicatorNodeIds = new HashSet<>();
        Set<Integer> indicatorIds = new HashSet<>();
        Set<Integer> operationIds = new HashSet<>();
        Set<Integer> weightAllocationIds = new HashSet<>();
        Set<Integer> dataItemIds = new HashSet<>();

        // 获取indicatorIds
        List<TreeNode<IndicatorEvaluationRecordVo>> targetData = treeNodes;
        while (CollectionUtil.isNotEmpty(targetData)) {
            List<TreeNode<IndicatorEvaluationRecordVo>> tmpData = new ArrayList<>();

            for (TreeNode<IndicatorEvaluationRecordVo> treeNode : targetData) {
                tmpData.addAll(treeNode.getChildren());
                IndicatorEvaluationRecordVo nodeValue = treeNode.getNodeValue();
                indicatorNodeIds.add(nodeValue.getIndicatorNodeId());
            }
            targetData = tmpData;
        }

        Map<Integer, IndicatorSystemNode> systemNodeMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(indicatorNodeIds)) {
            List<IndicatorSystemNode> indicatorSystemNodes = nodeService.listByIds(indicatorNodeIds);
            systemNodeMap.putAll(indicatorSystemNodes.stream().collect(Collectors.toMap(IndicatorSystemNode::getId, a -> a, (a1, a2) -> a2)));

            indicatorIds.addAll(indicatorSystemNodes.stream().map(IndicatorSystemNode::getIndicatorId).distinct().collect(Collectors.toList()));
            operationIds.addAll(indicatorSystemNodes.stream().map(IndicatorSystemNode::getOperatorId).distinct().collect(Collectors.toList()));
            weightAllocationIds.addAll(indicatorSystemNodes.stream().map(IndicatorSystemNode::getWeightAllocationId).distinct().collect(Collectors.toList()));
        }

        Map<Integer, IndicatorInfo> indicatorInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(indicatorIds)) {
            List<IndicatorInfo> indicatorInfos = iIndicatorInfoService.listByIds(indicatorIds);
            operationIds.addAll(indicatorInfos.stream().map(IndicatorInfo::getIndicatorOperatorId).filter(Objects::nonNull).collect(Collectors.toList()));
            indicatorInfoMap.putAll(iIndicatorInfoService.listByIds(indicatorIds).stream().collect(Collectors.toMap(IndicatorInfo::getId, a -> a, (a1, a2) -> a2)));
        }

        Map<Integer, OperatorInfo> operatorInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(operationIds)) {
            List<OperatorInfo> operatorInfos = operatorInfoService.listByIds(operationIds);
            dataItemIds = operatorInfos.stream().filter(a -> IndicatorInfoType.BASIC != a.getType()).flatMap(a -> {
                String data = a.getData();
                JSONObject jsonObject = JSON.parseObject(data);
                JSONArray dataVariables = jsonObject.getJSONArray("dataVariables");
                List<Integer> tmpDataItemIds = new ArrayList<>();
                for (Object object : dataVariables) {
                    JSONObject tmpJsonObj = (JSONObject) object;
                    Integer dataItemId = tmpJsonObj.getInteger("dataItemId");
                    tmpDataItemIds.add(dataItemId);
                }
                return tmpDataItemIds.stream();
            }).collect(Collectors.toSet());
            operatorInfoMap.putAll(operatorInfos.stream().collect(Collectors.toMap(OperatorInfo::getId, a -> a, (a1, a2) -> a2)));
        }

        Map<Integer, WeightAllocation> weightAllocationMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(weightAllocationIds)) {
            weightAllocationMap.putAll(weightAllocationService.listByIds(weightAllocationIds).stream().collect(Collectors.toMap(WeightAllocation::getId, a -> a, (a1, a2) -> a2)));
        }

        Map<Integer, DataItemInfo> dataItemInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(dataItemIds)) {
            dataItemInfoMap.putAll(dataItemInfoService.listByIds(dataItemIds).stream().collect(Collectors.toMap(DataItemInfo::getId, a -> a, (a1, a2) -> a2)));
        }


        // 补充数据
        indicatorInfoMap.values().forEach(a -> {
            IndicatorInfoExport indicatorInfoExport = new IndicatorInfoExport();
            indicatorInfoExport.from(a, operatorInfoMap);
            indicatorInfoExports.add(indicatorInfoExport);
        });

        operatorInfoMap.values().forEach(a -> {
            OperatorInfoExport operatorInfoExport = new OperatorInfoExport();
            operatorInfoExport.from(a, dataItemInfoMap);
            operatorInfoExports.add(operatorInfoExport);
        });

        // 获取indicatorIds
        copyIndicatorEvaluationRecord(treeNodes, systemNodeMap, indicatorInfoMap, operatorInfoMap, weightAllocationMap, indicatorEvaluationRecordExports);
    }


    /**
     * 拷贝指标记录数据
     *
     * @param dataList
     * @param systemNodeMap
     * @param indicatorInfoMap
     * @param operatorInfoMap
     * @param weightAllocationMap
     * @param exports
     */
    private void copyIndicatorEvaluationRecord(List<TreeNode<IndicatorEvaluationRecordVo>> dataList, Map<Integer, IndicatorSystemNode> systemNodeMap,
                                               Map<Integer, IndicatorInfo> indicatorInfoMap,
                                               Map<Integer, OperatorInfo> operatorInfoMap, Map<Integer, WeightAllocation> weightAllocationMap,
                                               List<IndicatorEvaluationRecordExport> exports) {
        if (CollectionUtil.isEmpty(dataList)) {
            return;
        }
        for (TreeNode<IndicatorEvaluationRecordVo> treeNode : dataList) {
            IndicatorEvaluationRecordVo nodeValue = treeNode.getNodeValue();
            IndicatorEvaluationRecordExport indicatorEvaluationRecordExport = new IndicatorEvaluationRecordExport();
            indicatorEvaluationRecordExport.from(nodeValue, systemNodeMap, indicatorInfoMap, operatorInfoMap, weightAllocationMap);
            exports.add(indicatorEvaluationRecordExport);
            indicatorEvaluationRecordExport.setChildren(new ArrayList<>());
            copyIndicatorEvaluationRecord(treeNode.getChildren(), systemNodeMap, indicatorInfoMap, operatorInfoMap, weightAllocationMap, indicatorEvaluationRecordExport.getChildren());
        }
    }

    @Override
    public List<IndicatorEvaluationRecordVo> listByRecordId(Integer recordId, String level, Integer resultLevel, String key) {
        trainingEvaluationAccess.requireResultAccess(recordId);
        if (StringUtils.isEmpty(level)) {
            level = Constants.DEFAULT_LEVEL_FILTER;
        }
        List<Integer> levels = Arrays.stream(level.split(Constants.GLOBAL_SPLIT_CHAR)).map(Integer::parseInt).collect(Collectors.toList());
        LambdaQueryWrapper<IndicatorEvaluationRecord> wrapper = new LambdaQueryWrapper<IndicatorEvaluationRecord>()
                .eq(resultLevel != null, IndicatorEvaluationRecord::getResultLevel, resultLevel)
                .eq(IndicatorEvaluationRecord::getRecordId, recordId);
        List<IndicatorEvaluationRecord> list = list(wrapper);
        if (list.size() == 0) {
            return new ArrayList<>();
        }
        List<Integer> nodeIds = list.stream().map(IndicatorEvaluationRecord::getIndicatorNodeId).collect(Collectors.toList());
        //nodeId-level
        Map<Integer, Integer> indicatorLevelMap = nodeService.getNodeIndicatorLevelMap(nodeIds);
        Map<Integer, IndicatorSystemNode> nodeMap = nodeService.listByIds(nodeIds)
                .stream()
                .collect(Collectors.toMap(IndicatorSystemNode::getId, e -> e));

        List<DataItemInfo> itemInfos = dataItemInfoService.list();
        Map<Integer, DataItemInfo> itemMap = itemInfos.stream().collect(Collectors.toMap(DataItemInfo::getId, a -> a, (a1, a2) -> a2));

        return list.stream().map(e -> {
            IndicatorEvaluationRecordVo vo = BeanUtil.copyProperties(e, IndicatorEvaluationRecordVo.class);
            IndicatorSystemNode node = nodeMap.get(e.getIndicatorNodeId());
            Integer inLevel = indicatorLevelMap.get(node.getId());
            vo.setIndicatorLevel(inLevel);
            vo.setIndicatorNodeName(node.getName());
            vo.setParentIndicatorNodeId(node.getParentId());
            IndicatorEvaluateResultLevelEnum resultLevelEnum = IndicatorEvaluateResultLevelEnum.valueOf(e.getResultLevel());
            vo.setResultLevelStr(resultLevelEnum.getName());
            if (BaseUtils.isNotEmpty(e.getScoreJson())) {
                Map<String, Double> scoreMap = new HashMap<>();
                Map<Integer, BigDecimal> map = JSONObject.parseObject(e.getScoreJson(), Map.class);
                map.entrySet().forEach(entry -> {
                    if (itemMap.containsKey(entry.getKey())) {
                        scoreMap.put(itemMap.get(entry.getKey()).getName(), entry.getValue().doubleValue());
                    }
                });
                vo.setScoreMap(scoreMap);
            }
            return vo;
        }).filter(e -> (levels.contains(e.getIndicatorLevel()))
                && (resultLevel == null || resultLevel.equals(e.getResultLevel()))
                && (StringUtils.isEmpty(key) || e.getIndicatorNodeName().contains(key)))
                .collect(Collectors.toList());
    }

    @Override
    public EvaluationDataListVo getItemData(Integer configId, Integer nodeId, Integer dataItemId) {
        trainingEvaluationAccess.requireConfigAccess(configId);
        IndicatorSystemDataSetConfig config = configService.getById(configId);
        if (config == null) {
            throw new EeServiceException("配置不存在");
        }
        DataItemInfo dataItemInfo = dataItemInfoMapper.selectById(dataItemId);
        if (dataItemInfo == null) {
            throw new ServiceException("数据项不存在");
        }
        String itemName = dataItemInfo.getName();
        if (dataItemInfo.getItemType() == DataItemTypeEnum.DYNAMIC) {
            //TODO 是否需要过滤超范围数据？
            return getDynamicEvaluationDataListVo(configId, nodeId, dataItemId, itemName);
        } else if (dataItemInfo.getItemType() == DataItemTypeEnum.STATIC) {
            //文件数据
            List<EvaluationFileData> fileData = fileDataMapper.selectList(Wrappers.<EvaluationFileData>lambdaQuery()
                    .eq(EvaluationFileData::getItemName, itemName)
                    .eq(EvaluationFileData::getDataSetId, config.getDataSetId()));
            if (CollectionUtil.isEmpty(fileData)) {
                // 从动态数据表找
                return getDynamicEvaluationDataListVo(configId, nodeId, dataItemId, itemName);
            }

            EvaluationDataListVo vo = new EvaluationDataListVo();
            List<List<String>> data = fileData.stream()
                    .flatMap(e -> {
                        String fileContent = e.getFileContent();
                        CsvData csvRows = CsvUtil.getReader(new CsvReadConfig().setBeginLineNo(1)).readFromStr(fileContent);
                        return csvRows.getRows().stream();
                    }).map(CsvRow::getRawList)
                    .collect(Collectors.toList());
            vo.setHeader(Arrays.asList(fileData.get(0).getItemFor(), fileData.get(0).getItemName()));
            vo.setData(data);
            return vo;
        }
        throw new ServiceException("未实现");
    }

    @NotNull
    private EvaluationDataListVo getDynamicEvaluationDataListVo(Integer configId, Integer nodeId, Integer dataItemId, String itemName) {
        //查询指标项对应的评估数据信息
        List<EvaluationDataInfo> dataInfoList = nodeService.getNodeRelatedDataInfos(nodeId, configId)
                .stream()
                .filter(e -> dataItemId.equals(e.getDataItemId()))
                .collect(Collectors.toList());
        //整理评估数据信息id
        List<Integer> infoIds = dataInfoList.stream().map(EvaluationDataInfo::getId).collect(Collectors.toList());
        //查询评估数据
        List<EvaluationData> list = dataService.listByInfoIds(infoIds);
        //将查询到的数据按时间分组,求平均值
        Map<Double, Double> dataMap = list.stream()
                .collect(Collectors.groupingBy(EvaluationData::getTime, Collectors.averagingDouble(EvaluationData::getData)));
        List<EvaluationData> groupedList = dataMap.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    EvaluationData data = new EvaluationData();
                    data.setData(e.getValue());
                    data.setTime(e.getKey());
                    return data;
                })
                .collect(Collectors.toList());

        //将数据采样为固定数量
        List<EvaluationData> evaluationData = listSegmentByFormula(groupedList);
        List<List<String>> data = evaluationData.stream()
                .map(e -> Arrays.asList(String.valueOf(e.getData()), String.valueOf(e.getTime())))
                .collect(Collectors.toList());
        EvaluationDataListVo vo = new EvaluationDataListVo();
        vo.setHeader(Arrays.asList(itemName, "值"));
        vo.setData(data);
        return vo;
    }

    @Override
    public Map<String, Object> dataStatistic(Integer recordId, Integer oneLevel, Integer parentNodeId,
                                             Integer evaluateAim, Integer resultLevel, Integer capabilitySensitive) {
        TreeNode<IndicatorEvaluationRecordVo> parentNode = getParentNode(recordId, parentNodeId);
        List<IndicatorEvaluationRecordVo> children;
        if (Objects.equals(oneLevel, 1)) {
            children = parentNode.getChildren()
                    .stream()
                    .map(TreeNode::getNodeValue).collect(Collectors.toList());
        } else {
            children = parentNode.toValueList();
        }

        HashMap<String, Object> result = new HashMap<>();

        if (Objects.equals(evaluateAim, 1)) {
            List<Map<String, Object>> map = generateEvaluateAim(children);
            result.put("evaluateAim", map);
        }

        if (Objects.equals(resultLevel, 1)) {
            Map<String, Integer> map = generateResultLevel(children);
            result.put("resultLevel", map);
        }

        if (Objects.equals(capabilitySensitive, 1)) {
            List<Map<String, Object>> map = generateCapabilitySensitive(children);
            result.put("capabilitySensitive", map);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> contrastiveAnalysis(List<Integer> recordIds, Integer parentNodeId) {
        List<EvaluationRecordVo> recordVoList = recordService.listAll("")
                .stream()
                .filter(e -> recordIds.contains(e.getId()))
                .collect(Collectors.toList());

        //nodeName-评估记录Map
        Map<String, List<Map<String, Object>>> nameRecordsMap = recordVoList.stream()
                .flatMap(e -> {
                    List<TreeNode<IndicatorEvaluationRecordVo>> treeByRecordId = treeByRecordId(e.getId(), null, null, null);
                    if (treeByRecordId.size() == 0) {
                        return Stream.empty();
                    }
                    TreeNode<IndicatorEvaluationRecordVo> parentNode = treeByRecordId.get(0);
                    if (parentNodeId != null) {
                        parentNode = parentNode.subTree(parentNode.getId());
                    }
                    List<Map<String, Object>> nodeMapList = parentNode.toList().stream().map(n -> {
                        Map<String, Object> map = new HashMap<>();
                        //TODO 暂时增加id评估记录id区分相同数据集多次运行的结果
                        map.put(e.getRecordDataName() + "-" + e.getId(), n.getNodeValue().getEvaluateValue());
                        map.put("指标节点", n.getNodeValue().getIndicatorNodeName());
                        return map;
                    }).collect(Collectors.toList());
                    return nodeMapList.stream();
                })
                .collect(Collectors.groupingBy(e -> e.get("指标节点").toString()));
        return nameRecordsMap.values().stream()
                .map(list -> list.stream().reduce((a, b) -> {
                    a.putAll(b);
                    return a;
                }).orElseGet(HashMap::new))
                .collect(Collectors.toList());
    }

    /**
     * 生成指标评估结果对比（良好、优秀）
     */
    private Map<String, Integer> generateResultLevel(List<IndicatorEvaluationRecordVo> children) {
        Map<String, List<IndicatorEvaluationRecordVo>> map = children.stream().collect(Collectors.groupingBy(IndicatorEvaluationRecordVo::getResultLevelStr));
        return map.keySet().stream().collect(Collectors.toMap(k -> k, k -> map.get(k).size()));
    }

    /**
     * 生成能力灵敏度对比
     */
    private List<Map<String, Object>> generateCapabilitySensitive(List<IndicatorEvaluationRecordVo> children) {
        return children.stream()
                .sorted(Comparator.comparing(IndicatorEvaluationRecordVo::getSensitive).reversed())
                .map(e -> {
                    HashMap<String, Object> map = new HashMap<>();
                    map.put("indicatorName", e.getIndicatorNodeName());
                    map.put("sensitive", e.getSensitive());
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * 期望值和评估值对比
     */
    private List<Map<String, Object>> generateEvaluateAim(List<IndicatorEvaluationRecordVo> children) {
        return children.stream().map(e -> {
            HashMap<String, Object> map = new HashMap<>();
            map.put("indicatorName", e.getIndicatorNodeName());
            map.put("aimValue", e.getAimValue());
            map.put("evaluateValue", e.getEvaluateValue());
            return map;
        }).collect(Collectors.toList());
    }


    private TreeNode<IndicatorEvaluationRecordVo> getParentNode(Integer recordId, Integer parentNodeId) {
        List<TreeNode<IndicatorEvaluationRecordVo>> roots = treeByRecordId(recordId, null, null, null);
        if (roots.size() == 0) {
            throw new EeServiceException("找不到结果");
        }
        if (roots.size() > 1) {
            throw new EeServiceException("树结构存在多个根节点");
        }
        TreeNode<IndicatorEvaluationRecordVo> root = roots.get(0);

        TreeNode<IndicatorEvaluationRecordVo> parent = root;
        if (parentNodeId != null) {
            Map<Integer, TreeNode<IndicatorEvaluationRecordVo>> nodeMap = root.toMap();
            TreeNode<IndicatorEvaluationRecordVo> node = nodeMap.get(parentNodeId);
            if (node == null) {
                throw new EeServiceException("查找指标节点失败");
            }
            parent = node;
        }
        return parent;
    }

    /**
     * 分段统计
     */
    private List<EvaluationData> listSegmentByFormula(List<EvaluationData> list) {
        Integer segmentNum = configValue.getSegmentNumByFormula();
        String formulaData = configValue.getSegmentFormulaData();
        String formulaTime = configValue.getSegmentFormulaTime();
        if (list.size() < segmentNum) {
            return list;
        }
        ArrayList<EvaluationData> evaluationData = new ArrayList<>();
        List<Double> dataList = list.stream().map(EvaluationData::getData).collect(Collectors.toList());
        List<Double> timeList = list.stream().map(EvaluationData::getTime).collect(Collectors.toList());
        int size = list.size() / segmentNum;
        int remain = list.size() % segmentNum;
        int start = 0;
        for (int i = 0; i < segmentNum; i++) {
            int segmentSize = size + (remain > 0 ? 1 : 0);
            if (remain > 0) {
                remain--;
            }
            int end = start + segmentSize;
            double segmentData = Formula.calcOnePara(formulaData, dataList.subList(start, end));
            double segmentTime = Formula.calcOnePara(formulaTime, timeList.subList(start, end));
            EvaluationData data = new EvaluationData();
            data.setData(segmentData);
            data.setTime(segmentTime);
            evaluationData.add(data);
            start = end;
        }
        return evaluationData;
    }

}
