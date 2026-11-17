package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.vire.code.base.common.ResultPage;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.feign.entity.para.ScenarioListByIdsPara;
import com.vire.code.base.feign.entity.vo.ScenarioVo;
import com.vire.code.base.utils.*;
import com.vire.code.evaluate.consts.DataSetSourceType;
import com.vire.code.evaluate.consts.EvaluationType;
import com.vire.code.evaluate.consts.enums.ConfigTypeEnum;
import com.vire.code.evaluate.consts.enums.CsvItemMappingEnum;
import com.vire.code.evaluate.entity.dto.IndicatorSystemNodeFullDto;
import com.vire.code.evaluate.entity.form.IndicatorSystemDataSetConfigSaveForm;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.*;
import com.vire.code.evaluate.evaluatecalc.CalcTreeNode;
import com.vire.code.evaluate.evaluatecalc.LeafTreeNode;
import com.vire.code.evaluate.evaluatecalc.WeightTreeNode;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.IndicatorSystemDataSetConfigMapper;
import com.vire.code.evaluate.service.*;
import com.vire.code.evaluate.utils.PDFUtils;
import com.vire.code.evaluate.utils.TreeNodeUtil;
import com.vire.code.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * 指标-数据集配置 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IndicatorSystemDataSetConfigServiceImpl extends ServiceImpl<IndicatorSystemDataSetConfigMapper, IndicatorSystemDataSetConfig> implements IIndicatorSystemDataSetConfigService {
    public static final Logger LOGGER = LoggerFactory.getLogger(IndicatorSystemDataSetConfigServiceImpl.class);
    private static final Pattern REPORT_DATE_PATTERN = Pattern.compile("^(\\d{4})年(\\d{1,2})月$");
    private static final Pattern INVALID_REPORT_FILE_NAME_PATTERN = Pattern.compile("[\\\\/:*?\"<>|\\p{Cntrl}]");
    private static final Pattern TRAILING_REPORT_FILE_NAME_PATTERN = Pattern.compile("[.\\s]+$");

    @Autowired
    private IDataSetInfoService dataSetInfoService;
    @Autowired
    private ScenarioFeignClient scenarioFeignClient;
    @Autowired
    private IIndicatorSystemService systemService;
    @Autowired
    private IIndicatorSystemNodeService systemNodeService;
    @Autowired
    private IEvaluationRecordService recordService;
    @Autowired
    private IIndicatorEvaluationRecordService indicatorEvaluationRecordService;
    @Autowired
    private IIndicatorDataRelationService relationService;
    @Autowired
    private IEvaluationDataInfoService evaluationDataInfoService;
    @Autowired
    private IEvaluationDataService evaluationDataService;
    @Autowired
    private IIndicatorSystemNodeService nodeService;
    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private TrainingEvaluationAccess trainingEvaluationAccess;

    @Override
    public Integer runConfigTaskAfter(Integer configId) {
        trainingEvaluationAccess.requireConfigAccess(configId);
        //查询运行配置的体系
        IndicatorSystemDataSetConfig config = getById(configId);
        if (config == null) {
            throw new EeServiceException("配置id不存在");
        }
        Integer systemId = config.getIndicatorSystemId();
        //查询出配置的树结构，绑定的数据
        List<IndicatorSystemNodeFullDto> nodeVos = systemNodeService.nodeDtosBySystemId(systemId);
        //节点转换
        List<CalcTreeNode> treeNodeList = nodeVos.stream()
                .map(dto -> {
                    int level = dto.getIndicatorInfoDto().getLevel();
                    CalcTreeNode node;
                    if (level == 3) {
                        //叶子节点
                        node = new LeafTreeNode(dto, config);
                    } else {
                        //非叶子节点
                        node = new WeightTreeNode(dto, config);
                    }
                    return node;
                }).collect(Collectors.toList());
        if (treeNodeList.isEmpty()) {
            throw new EeServiceException("没有指标节点,请添加指标节点");
        }
        //将数据拼接为树结构
        CalcTreeNode root = TreeNodeUtil.toTree(treeNodeList);

        //验证树结构是否缺失配置信息
        root.verifyTree();

        //存储评估记录信息
        EvaluationRecord record = new EvaluationRecord();
        record.setConfigId(configId);
        record.setType(EvaluationType.AFTER);
        record.setRecordTime(LocalDateTime.now());
        //TODO 记录执行用户
        record.setRunUserId("system");
        record.setRunUserName("system");
        recordService.save(record);

        ArrayList<IndicatorEvaluationRecord> indicatorEvaluationRecords = new ArrayList<>();
        //递归计算
        double res = root.call(record.getId(), 1d, indicatorEvaluationRecords);
        LOGGER.info("最终计算结果：{}", res);

        //保存所有指标记录
        indicatorEvaluationRecordService.saveBatch(indicatorEvaluationRecords);
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer saveConfig(IndicatorSystemDataSetConfigSaveForm form) {
        trainingEvaluationAccess.requireConfigAccess(form.getId());
        // 1.处理信息集实体类
        DataSetInfo dataSetInfo = handlerDataSetInfo(form.getDataSource(),form.getTaskName(),form.getDataSetId());
        // 2.关联数据
        Map<String, Integer> itemMap = convertItemMap(form.getItemMap());
        // 3.保存
        IndicatorSystemDataSetConfig config = new IndicatorSystemDataSetConfig();
        config.setDataSetId(dataSetInfo.getId());
        config.setConfigType(form.getConfigType());
        config.setIndicatorSystemId(form.getIndicatorSystemId());
        config.setTaskName(form.getTaskName());
        config.setId(form.getId());
        saveOrUpdate(config);

        // 4.关联
        relationData(form.getDataSource(),form.getFileId(),form.getFile(),itemMap,config, form.getImportFlag());
        return config.getId();
    }

    private void relationData(Integer dataSource, Long fileId, MultipartFile file,Map<String, Integer> itemMap, IndicatorSystemDataSetConfig config, Integer importFlag) {
        // 进行默认的关联
        if (Objects.equals(dataSource, DataSetSourceType.EXTERNAL)) {
            InputStream is;
            if (fileId != null) {
                is = minioFeignClient.downloadFile(fileId);
            } else if (file != null) {
                try {
                    is = file.getInputStream();
                } catch (IOException e) {
                    throw new ServiceException("文件获取失败");
                }
            } else {
                throw new ServiceException("请上传文件");
            }
            try {
                if (itemMap != null) {
                    relationService.importEvaluateDataByExcel(config.getId(), itemMap, is, importFlag);
                }
            } catch (Exception e) {
                log.error("处理Excel数据异常", e);
                throw new ServiceException("处理Excel数据异常");
            }
        } else {
            // 指标体系3级节点 ID
            List<Integer> nodeIds = nodeService.nodeVosBySystemId(config.getIndicatorSystemId(), Collections.singletonList(3))
                    .stream().map(IndicatorSystemNodeVo::getId).collect(Collectors.toList());

            LambdaQueryWrapper<EvaluationDataInfo> query = Wrappers.<EvaluationDataInfo>lambdaQuery()
                    .eq(EvaluationDataInfo::getDataSetId, config.getDataSetId());

            List<EvaluationDataInfo> dataInfoList = evaluationDataInfoService.list(query);
            List<Integer> dataInfoIds = new ArrayList<>();
            for (EvaluationDataInfo evaluationDataInfo : dataInfoList) {
                Integer dataInfoId = evaluationDataInfo.getId();
                String dataInfoName = evaluationDataInfo.getName();
                dataInfoIds.add(dataInfoId);
                if (itemMap != null) {
                    evaluationDataInfo.setDataItemId(itemMap.get(dataInfoName));
                }
                evaluationDataInfoService.updateById(evaluationDataInfo);
            }

            if (CollectionUtils.isEmpty(nodeIds) || CollectionUtils.isEmpty(dataInfoList)) {
                return;
            }

            List<IndicatorDataRelation> relations = new ArrayList<>();
            for (Integer nodeId : nodeIds) {
                for (Integer dataInfoId : dataInfoIds) {
                    IndicatorDataRelation relation = new IndicatorDataRelation();
                    relation.setDataId(dataInfoId);
                    relation.setConfigId(config.getId());
                    relation.setIndicatorNodeId(nodeId);
                    relations.add(relation);
                }
            }

            relationService.saveBatch(relations);
        }
    }

    private Map<String, Integer> convertItemMap(String itemMapStr) {
        Map<String, Integer> itemMap = null;
        if (itemMapStr != null) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                itemMap = mapper.readValue(itemMapStr,
                        TypeFactory.defaultInstance().constructMapType(Map.class, String.class, Integer.class)
                );
                itemMap = itemMap.entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> CsvItemMappingEnum.normalizeKey(entry.getKey()),
                                Map.Entry::getValue,
                                (first, second) -> second));
            } catch (JsonProcessingException e) {
                throw new ServiceException("itemMap 解析失败");
            }
        }
        return itemMap;
    }

    private DataSetInfo handlerDataSetInfo(Integer dataSource, String taskName, Integer dataSetId) {
        DataSetInfo dataSetInfo;
        if (Objects.equals(dataSource, DataSetSourceType.EXTERNAL)) {
            //外部数据，直接新建数据源
            DataSetInfo info = new DataSetInfo();
            info.setDataSource(DataSetSourceType.EXTERNAL);
            info.setName("外部数据_" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss"));
            info.setTaskName(taskName);
            dataSetInfoService.save(info);
            dataSetInfo = info;
        } else {
            dataSetInfo = dataSetInfoService.getById(dataSetId);
            if (dataSetInfo == null) {
                throw new EeServiceException("数据源不存在");
            }
            dataSetInfo.setDataSource(DataSetSourceType.SCENARIO);
            dataSetInfoService.updateById(dataSetInfo);
        }
        return dataSetInfo;
    }


    @Override
    public ResultPage<IndicatorSystemDataSetConfigVo> listAll(Long current, Long size) {
        Set<Integer> excludedConfigIds = trainingEvaluationAccess.otherTeachersConfigIds();
        List<IndicatorSystemDataSetConfig> list = lambdaQuery()
                .notIn(!excludedConfigIds.isEmpty(), IndicatorSystemDataSetConfig::getId, excludedConfigIds)
                .list();

        Collections.reverse(list);

        if (list.size() == 0) {
            return null;
//            return new ArrayList<>();
        }
        List<Integer> systemIds = list.stream().map(IndicatorSystemDataSetConfig::getIndicatorSystemId).collect(Collectors.toList());
        List<Integer> dataSetIds = list.stream().map(IndicatorSystemDataSetConfig::getDataSetId).collect(Collectors.toList());


        Map<Integer, IndicatorSystem> systemMap = systemService.listByIds(systemIds)
                .stream()
                .collect(Collectors.toMap(IndicatorSystem::getId, d -> d));
        //配置id-想定
        Map<Integer, ScenarioVo> scenarioMap = getScenarioMapByConfigs(list);
        //dataSetId-dataSetInfo
        Map<Integer, DataSetInfo> dataSetMap = dataSetIds.size() == 0
                ? new HashMap<>()
                : dataSetInfoService.listByIds(dataSetIds)
                .stream()
                .collect(Collectors.toMap(DataSetInfo::getId, e -> e));
        List<IndicatorSystemDataSetConfigVo> collect = list.stream()
                .map(e -> {
                    IndicatorSystemDataSetConfigVo vo = BeanUtil.copyProperties(e, IndicatorSystemDataSetConfigVo.class);
                    if (e.getIndicatorSystemId() != null) {
                        IndicatorSystem system = systemMap.get(e.getIndicatorSystemId());
                        if (system != null) {
                            vo.setIndicatorSystemName(system.getName());
                        }
                    }
                    if (e.getDataSetId() != null) {
                        if (dataSetMap.containsKey(e.getDataSetId())) {
                            DataSetInfo info = dataSetMap.get(e.getDataSetId());
                            vo.setDataSetId(e.getDataSetId());
                            vo.setDataSource(info.getDataSource());
                            vo.setDataSetName(info.getName());
                            vo.setTaskName(e.getTaskName());
                            String configTypeName = ConfigTypeEnum.getConfigTypeEnumByCode(vo.getConfigType());
                            vo.setConfigTypeName(configTypeName);
                        }
                    }
                    Integer configId = e.getId();
                    ScenarioVo scenario = scenarioMap.get(configId);
                    if (scenario != null) {
                        vo.setScenarioId(scenario.getId());
                        vo.setScenarioName(scenario.getScenarioName());
                    }

                    List<DataItemInfoVo> systemDataItems = nodeService.getSystemDataItems(e.getIndicatorSystemId());
                    if (CollUtils.isNotEmpty(systemDataItems)) {
                        Integer dataSetId = e.getDataSetId();
                        // 根据数据集ID查询数据
                        List<EvaluationDataInfo> evaluationDataInfos = evaluationDataInfoService.selectListByDataSetId(dataSetId);
                        evaluationDataInfos = CollUtils.filterToList(evaluationDataInfos,item -> ObjectUtil.isNotNull(item.getDataItemId()));
//                        Map<Integer, EvaluationDataInfo> evaluationDataInfoMap = CollUtils.listToMap(evaluationDataInfos, EvaluationDataInfo::getDataItemId);
                        Map<Integer, List<EvaluationDataInfo>> evaluationMap = CollUtils.groupBy(evaluationDataInfos, EvaluationDataInfo::getDataItemId);
                        for (DataItemInfoVo systemDataItem : systemDataItems) {
                            if (evaluationMap.containsKey(systemDataItem.getId())) {
                                List<EvaluationDataInfo> evaluationDatas = evaluationMap.get(systemDataItem.getId());
                                systemDataItem.setHeaderName(evaluationDatas.get(0).getName());
                            }
                        }
                    }
                    vo.setDataItemList(systemDataItems);

                    return vo;
                })
                .collect(Collectors.toList());

        ResultPage<IndicatorSystemDataSetConfigVo> page = ResultPage.fromAllData(current, size, collect);
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IndicatorSystemDataSetConfig copy(Integer id) {
        trainingEvaluationAccess.requireConfigAccess(id);
        IndicatorSystemDataSetConfig config = getById(id);
        // 查询数据集数据
        DataSetInfo dataSetInfo = dataSetInfoService.getById(config.getDataSetId());
        // 根据名称查询到旧数据
        String taskName = dataSetInfo.getTaskName();
        String splitTaskName = copyCheckData(taskName);
        List<DataSetInfo> oldDataInfo = dataSetInfoService.list(new LambdaQueryWrapper<DataSetInfo>().like(DataSetInfo::getTaskName, splitTaskName));
        List<String> nameTaskList = oldDataInfo.stream().map(DataSetInfo::getTaskName).collect(Collectors.toList());
        String copyTaskName = checkName(splitTaskName, nameTaskList);
        // 查询数据集节点
        List<EvaluationDataInfo> evaluationDataInfos = evaluationDataInfoService.list(new LambdaQueryWrapper<EvaluationDataInfo>().eq(EvaluationDataInfo::getDataSetId, dataSetInfo.getId()));
        // 数据集保存
        dataSetInfo.setId(null);
        dataSetInfo.setTaskName(copyTaskName);
        dataSetInfoService.save(dataSetInfo);
        // 数据集节点保存
        evaluationDataInfos.forEach(e -> {
            List<EvaluationData> evaluationData = evaluationDataService.list(new LambdaQueryWrapper<EvaluationData>().eq(EvaluationData::getEvaluationDataId, e.getId()));

            e.setDataSetId(dataSetInfo.getId());
            evaluationDataInfoService.save(e);

            for (EvaluationData evaluationDatum : evaluationData) {
                evaluationDatum.setEvaluationDataId(e.getId());
                evaluationDataService.save(evaluationDatum);
            }
        });

        // 查询指标体系信息并保存
        IndicatorSystem indicatorSystemById = systemService.getById(config.getIndicatorSystemId());
        String name = indicatorSystemById.getName();
        String splitName = copyCheckData(name);
        // 根据名称查询到旧数据
        List<IndicatorSystem> oldSystem = systemService.list(new LambdaQueryWrapper<IndicatorSystem>().like(IndicatorSystem::getName, splitName));
        // copy后的名字
        List<String> nameList = oldSystem.stream().map(IndicatorSystem::getName).collect(Collectors.toList());
        String copyName = checkName(splitName, nameList);
        indicatorSystemById.setId(null);
        indicatorSystemById.setName(copyName);
        indicatorSystemById.setIsCopy(1);
        systemService.save(indicatorSystemById);

        // 查询到新copy后的数据
        List<IndicatorSystem> systemList = systemService.list(new LambdaQueryWrapper<IndicatorSystem>().eq(IndicatorSystem::getName, indicatorSystemById.getName()));
        Integer sysId = systemList.get(systemList.size() - 1).getId();

        // 节点数据copy新增
        List<IndicatorSystemNode> systemNodes = systemNodeService.list(new LambdaQueryWrapper<IndicatorSystemNode>().eq(IndicatorSystemNode::getIndicatorSystemId, config.getIndicatorSystemId()));
        Integer newId = null;
        for (IndicatorSystemNode n : systemNodes) {
            n.setIndicatorSystemId(sysId);
            n.setParentId(newId);
            systemNodeService.save(n);
            newId = n.getId();
        }

        config.setId(null);
        config.setIndicatorSystemId(sysId);
        config.setDataSetId(dataSetInfo.getId());
        save(config);


        // 把节点关联数据也复制
        List<IndicatorDataRelation> list = relationService.lambdaQuery().eq(IndicatorDataRelation::getConfigId, id).list();
        list.forEach(a -> {
            a.setIndicatorNodeId(systemNodes.get(systemNodes.size() - 1).getId());
            a.setConfigId(config.getId());
        });
        relationService.saveBatch(list);
        return config;
    }

    @Override
    public Map<Integer, ScenarioVo> getScenarioMapByIds(List<Integer> ids) {
        if (ids.size() == 0) {
            return new HashMap<>();
        }
        List<IndicatorSystemDataSetConfig> list = listByIds(ids);
        return getScenarioMapByConfigs(list);
    }

    @Override
    public Map<Integer, DataSetInfo> getDataSetByIds(List<Integer> ids) {
        List<IndicatorSystemDataSetConfig> configs = listByIds(ids);
        List<Integer> dataSetIds = configs.stream()
                .map(IndicatorSystemDataSetConfig::getDataSetId)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, DataSetInfo> dataSetInfoMap;
        //dataSetId-dataSet
        if (CollectionUtil.isNotEmpty(dataSetIds)) {
            dataSetInfoMap = dataSetInfoService.listByIds(dataSetIds)
                    .stream()
                    .collect(Collectors.toMap(DataSetInfo::getId, e -> e));
        } else {
            dataSetInfoMap = new HashMap<>();
        }

        for (IndicatorSystemDataSetConfig config : configs) {
            for (Integer dataSetId : dataSetInfoMap.keySet()) {
                if (Objects.equals(config.getDataSetId(), dataSetId)) {
                    dataSetInfoMap.get(dataSetId).setTaskName(config.getTaskName());
                }
            }
        }
        return CommonUtil.toMap(configs, IndicatorSystemDataSetConfig::getId, e -> {
            Integer dataSetId = e.getDataSetId();
            return dataSetInfoMap.get(dataSetId);
        });

    }

    @Override
    public Map<Integer, IndicatorSystem> getIndicatorSystemByIds(List<Integer> ids) {
        List<IndicatorSystemDataSetConfig> configs = listByIds(ids);
        List<Integer> systemIds = configs.stream()
                .map(IndicatorSystemDataSetConfig::getIndicatorSystemId)
                .distinct()
                .collect(Collectors.toList());

        Map<Integer, IndicatorSystem> systemMap;
        //systemId-system
        if (CollectionUtil.isNotEmpty(systemIds)) {
            systemMap = systemService.listByIds(systemIds)
                    .stream()
                    .collect(Collectors.toMap(IndicatorSystem::getId, e -> e));
        } else {
            systemMap = new HashMap<>();
        }

        return CommonUtil.toMap(configs, IndicatorSystemDataSetConfig::getId, e -> {
            Integer systemId = e.getIndicatorSystemId();
            return systemMap.get(systemId);
        });

    }

    @Override
    public boolean del(Integer id) {
        trainingEvaluationAccess.requireConfigAccess(id);
        IndicatorSystemDataSetConfig config = getById(id);
        // 查询指标体系信息并保存
        IndicatorSystem indicatorSystemById = systemService.getById(config.getIndicatorSystemId());
        if (indicatorSystemById.getIsCopy() == 1) {
            // 查询数据集数据
            DataSetInfo dataSetInfo = dataSetInfoService.getById(config.getDataSetId());
            // 查询数据集节点
            List<EvaluationDataInfo> evaluationDataInfos = evaluationDataInfoService.list(new LambdaQueryWrapper<EvaluationDataInfo>().eq(EvaluationDataInfo::getDataSetId, dataSetInfo.getId()));
            List<Integer> dataInfoIds = evaluationDataInfos.stream().map(EvaluationDataInfo::getId).collect(Collectors.toList());
            // 数据集删除
            dataSetInfoService.removeById(config.getDataSetId());
            // 数据集节点删除
            evaluationDataInfoService.remove(new LambdaQueryWrapper<EvaluationDataInfo>().eq(EvaluationDataInfo::getDataSetId, dataSetInfo.getId()));
            for (Integer infoId : dataInfoIds) {
                evaluationDataService.remove(new LambdaQueryWrapper<EvaluationData>().eq(EvaluationData::getEvaluationDataId, infoId));
            }
            // 指标体系删除
            systemService.removeById(config.getIndicatorSystemId());
            // 节点数据删除
            systemNodeService.remove(new LambdaQueryWrapper<IndicatorSystemNode>().eq(IndicatorSystemNode::getIndicatorSystemId, id));
        }
        removeById(id);
        return true;
    }

    @Override
    public void exportWord(Integer recordId,
                           MultipartFile[] files,
                           String locale,
                           String translations,
                           HttpServletResponse response) throws Exception {
        String reportLocale = normalizeReportLocale(locale);
        Map<String, String> translationMap = parseReportTranslations(translations);
        Map<String, Object> paramMap = buildParamMap(recordId, reportLocale, translationMap);
        Map<Integer,List<Map<String,Object>>> tableDataMap = buildTableDataMap(recordId, reportLocale, translationMap);
        Map<String,List<String>> captionImageMap = buildCaptionImageListMap(files);
        String fileName = buildReportFileName(paramMap, reportLocale, translationMap, ".docx");

        WordExportUtil.exportWordWithCaptionImageLists(
                response,
                "/templates/word/evaluation_task.docx",
                fileName,
                paramMap,
                tableDataMap,
                captionImageMap,
                document -> translateReportDocument(document, reportLocale, translationMap));
    }

    private Map<Integer, List<Map<String, Object>>> buildTableDataMap(Integer recordId,
                                                                      String locale,
                                                                      Map<String, String> translations) {
        List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes = indicatorEvaluationRecordService.treeByRecordId(recordId, null, null, null);
        Map<Integer,List<Map<String,Object>>> tableDataMap = new HashMap<>();
        List<Map<String,Object>> tableList = fillTableList(treeNodes, locale, translations);
        tableDataMap.put(1,tableList);
        return tableDataMap;
    }

    @Override
    public void exportPDF(Integer recordId,
                          MultipartFile[] files,
                          String locale,
                          String translations,
                          HttpServletResponse response) throws Exception {
        String reportLocale = normalizeReportLocale(locale);
        Map<String, String> translationMap = parseReportTranslations(translations);
        Map<String, Object> paramMap = buildParamMap(recordId, reportLocale, translationMap);
        Map<Integer,List<Map<String,Object>>> tableDataMap = buildTableDataMap(recordId, reportLocale, translationMap);
        Map<String,List<String>> captionImageMap = buildCaptionImageListMap(files);
        XWPFDocument doc = WordExportUtil.buildXWPFDocumentWithCaptionImageLists(
                "/templates/word/evaluation_task.docx",
                paramMap,
                tableDataMap,
                captionImageMap);
        translateReportDocument(doc, reportLocale, translationMap);
        PDFUtils.exportPDF(buildReportFileName(paramMap, reportLocale, translationMap, ".pdf"),doc,response);
    }

    private String buildReportFileName(Map<String, Object> paramMap,
                                       String locale,
                                       Map<String, String> translations,
                                       String extension) {
        String fileName = sanitizeReportFileName(Objects.toString(paramMap.get("recordDataName"), ""));
        if (StringUtils.isBlank(fileName)) {
            fileName = sanitizeReportFileName(translateReportText("效能评估", locale, translations));
        }
        return StringUtils.defaultIfBlank(fileName, "report") + extension;
    }

    private String sanitizeReportFileName(String fileName) {
        String sanitizedFileName = INVALID_REPORT_FILE_NAME_PATTERN.matcher(StringUtils.trimToEmpty(fileName))
                .replaceAll("_");
        return TRAILING_REPORT_FILE_NAME_PATTERN.matcher(sanitizedFileName).replaceAll("");
    }

    private Map<String,Object> buildParamMap(Integer recordId, String locale, Map<String, String> translations) {
        EvaluationRecordVo recordVo = recordService.getRecordVOById(recordId);
        if (ObjectUtil.isNull(recordVo)) {
            throw new ServiceException("记录为空");
        }

        Map<String,Object> paramMap = new HashMap<>();
        paramMap.put("year", String.valueOf(DateUtils.getCurrentYear()));
        paramMap.put("month", String.valueOf(DateUtils.getCurrentMonth()));
        paramMap.put("taskName", translateReportText(recordVo.getIndicatorSystemName(), locale, translations));
        paramMap.put("recordDataName", translateReportText(recordVo.getRecordDataName(), locale, translations));
        paramMap.put("scenarioName", translateReportText(recordVo.getScenarioName(), locale, translations));
        paramMap.put("indicatorSystemName", translateReportText(recordVo.getIndicatorSystemName(), locale, translations));
        paramMap.put("type", translateReportText(getEvaluationTypeName(recordVo.getType()), locale, translations));
        paramMap.put("runUserName", translateReportText(recordVo.getRunUserName(), locale, translations));
        paramMap.put("recordTime",recordVo.getRecordTime());
        return paramMap;
    }

    private String getEvaluationTypeName(Integer type) {
        if (Objects.equals(type, 0)) {
            return "实时评估";
        }
        if (Objects.equals(type, 1)) {
            return "事后评估";
        }
        return "定时评估";
    }

    /**
     * 兼容旧版报告图片协议和带折线统计图的新版协议。
     * 旧版顺序为 N 张统计图、N 张差距图、1 张灵敏度图、1 张任务结构图；
     * 新版在差距图后增加 1 张折线统计图。
     */
    private Map<String, List<String>> buildCaptionImageListMap(MultipartFile[] files) throws IOException {
        if (ObjectUtil.isNull(files) || files.length < 4) {
            throw new ServiceException("文件参数错误");
        }
        boolean hasLineStatistics = files.length >= 5 && (files.length - 3) % 2 == 0;
        int trailingImageCount = hasLineStatistics ? 3 : 2;
        if ((files.length - trailingImageCount) % 2 != 0) {
            throw new ServiceException("文件参数错误");
        }
        int analysisImageCount = (files.length - trailingImageCount) / 2;
        int trailingImageIndex = analysisImageCount * 2;
        Map<String,List<String>> captionImageMap = new LinkedHashMap<>();
        captionImageMap.put("统计分析",uploadTempFiles(files,0,analysisImageCount));
        captionImageMap.put("能力差距分析",uploadTempFiles(files,analysisImageCount,analysisImageCount * 2));
        if (hasLineStatistics) {
            captionImageMap.put("折线统计",Collections.singletonList(FileUtils.uploadTemp(files[trailingImageIndex++])));
        }
        captionImageMap.put("能力灵敏度分析",Collections.singletonList(FileUtils.uploadTemp(files[trailingImageIndex++])));
        captionImageMap.put("任务结构视图",Collections.singletonList(FileUtils.uploadTemp(files[trailingImageIndex])));
        return captionImageMap;
    }

    private List<String> uploadTempFiles(MultipartFile[] files, int fromIndex, int toIndex) throws IOException {
        List<String> paths = new ArrayList<>();
        for (int index = fromIndex; index < toIndex; index++) {
            paths.add(FileUtils.uploadTemp(files[index]));
        }
        return paths;
    }

    private List<IndicatorEvaluationRecordVo> filterRecordByGELevel2(List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes) {
        if (CollUtils.isEmpty(treeNodes)) {
            return Collections.emptyList();
        }
        List<IndicatorEvaluationRecordVo> result = new ArrayList<>();
        doFilterRecordByGELevel2(result,treeNodes);
        return result;
    }

    private void doFilterRecordByGELevel2(List<IndicatorEvaluationRecordVo> result, List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes) {
        if (CollUtils.isEmpty(treeNodes)) {
            return;
        }
        for (TreeNode<IndicatorEvaluationRecordVo> treeNode : treeNodes) {
            IndicatorEvaluationRecordVo nodeValue = treeNode.getNodeValue();
            Integer indicatorLevel = nodeValue.getIndicatorLevel();
            if (indicatorLevel > 2) {
                continue;
            }
            result.add(nodeValue);
            doFilterRecordByGELevel2(result,treeNode.getChildren());
        }
    }

    private List<Map<String,Object>> fillTableList(List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes,
                                                   String locale,
                                                   Map<String, String> translations) {
        if (CollUtils.isEmpty(treeNodes)) {
            return Collections.emptyList();
        }
        List<Map<String,Object>> result = new ArrayList<>();
        doFillTableList(result, treeNodes, locale, translations);
        return result;
    }

    private void doFillTableList(List<Map<String,Object>> result,
                                 List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes,
                                 String locale,
                                 Map<String, String> translations) {
        if (CollUtils.isEmpty(treeNodes)) {
            return;
        }
        Map<String,Object> tableMap;
        for (TreeNode<IndicatorEvaluationRecordVo> treeNode : treeNodes) {
            tableMap = new HashMap<>();

            IndicatorEvaluationRecordVo nodeValue = treeNode.getNodeValue();
            tableMap.put("name", translateReportText(nodeValue.getIndicatorNodeName(), locale, translations));
            tableMap.put("level",nodeValue.getIndicatorLevel());
            tableMap.put("evaluateValue",nodeValue.getEvaluateValue());
            tableMap.put("aimValue",nodeValue.getAimValue());
            tableMap.put("result", translateReportText(nodeValue.getResultLevelStr(), locale, translations));
            result.add(tableMap);

            doFillTableList(result, treeNode.getChildren(), locale, translations);
        }
    }

    private String normalizeReportLocale(String locale) {
        return "en-US".equals(locale) || "ru-RU".equals(locale) ? locale : "zh-CN";
    }

    private Map<String, String> parseReportTranslations(String translations) {
        if (StringUtils.isBlank(translations)) {
            return Collections.emptyMap();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(
                    translations,
                    TypeFactory.defaultInstance().constructMapType(LinkedHashMap.class, String.class, String.class));
        } catch (JsonProcessingException exception) {
            throw new ServiceException("报告翻译参数错误");
        }
    }

    private String translateReportText(Object value, String locale, Map<String, String> translations) {
        if (ObjectUtil.isNull(value)) {
            return "";
        }
        String sourceText = String.valueOf(value);
        if ("zh-CN".equals(locale)) {
            return sourceText;
        }
        String translatedText = translations.get(sourceText);
        if (StringUtils.isNotBlank(translatedText)) {
            return translatedText;
        }
        String normalizedSourceText = sourceText.replaceAll("\\s+", "");
        for (Map.Entry<String, String> entry : translations.entrySet()) {
            if (entry.getKey().replaceAll("\\s+", "").equals(normalizedSourceText)
                    && StringUtils.isNotBlank(entry.getValue())) {
                return entry.getValue();
            }
        }
        return sourceText;
    }

    private String translateReportDate(String text, String locale) {
        if ("zh-CN".equals(locale)) {
            return text;
        }
        Matcher matcher = REPORT_DATE_PATTERN.matcher(text.trim());
        if (!matcher.matches()) {
            return text;
        }
        int monthValue = Integer.parseInt(matcher.group(2));
        Locale targetLocale = Locale.forLanguageTag(locale);
        String monthName = Month.of(monthValue).getDisplayName(TextStyle.FULL_STANDALONE, targetLocale);
        return "ru-RU".equals(locale)
                ? monthName + " " + matcher.group(1) + " г."
                : monthName + " " + matcher.group(1);
    }

    private void translateReportDocument(XWPFDocument document, String locale, Map<String, String> translations) {
        if ("zh-CN".equals(locale)) {
            return;
        }
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            translateReportParagraph(paragraph, locale, translations);
        }
        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        translateReportParagraph(paragraph, locale, translations);
                    }
                }
            }
        }
    }

    private void translateReportParagraph(XWPFParagraph paragraph,
                                          String locale,
                                          Map<String, String> translations) {
        String sourceText = paragraph.getText();
        if (StringUtils.isBlank(sourceText)) {
            return;
        }
        String translatedText = translateReportText(sourceText, locale, translations);
        if (translatedText.equals(sourceText)) {
            translatedText = translateReportDate(sourceText, locale);
        }
        if (translatedText.equals(sourceText)) {
            return;
        }
        List<XWPFRun> runs = paragraph.getRuns();
        if (CollUtils.isEmpty(runs)) {
            paragraph.createRun().setText(translatedText);
            return;
        }
        replaceReportRunText(runs.get(0), translatedText);
        for (int index = 1; index < runs.size(); index++) {
            replaceReportRunText(runs.get(index), "");
        }
    }

    private void replaceReportRunText(XWPFRun run, String text) {
        if (run.getCTR().sizeOfTArray() == 0) {
            run.setText(text);
        } else {
            run.setText(text, 0);
        }
    }

    /**
     * 通过配置项获取对应想定
     */
    private Map<Integer, ScenarioVo> getScenarioMapByConfigs(List<IndicatorSystemDataSetConfig> list) {
        if (list.size() == 0) {
            return new HashMap<>();
        }
        List<Integer> ids = list.stream().map(IndicatorSystemDataSetConfig::getId).collect(Collectors.toList());

        List<Integer> dataSetIds = list.stream().map(IndicatorSystemDataSetConfig::getDataSetId).collect(Collectors.toList());
        //数据集id-想定id 对应关系
        Map<Integer, Long> map = CommonUtil.toMap(dataSetInfoService.listByIds(dataSetIds), DataSetInfo::getId, DataSetInfo::getScenarioId);
        //配置id-数据集id
        Map<Integer, Integer> configSetMap = CommonUtil.toMap(list, IndicatorSystemDataSetConfig::getId, IndicatorSystemDataSetConfig::getDataSetId);

        //想定id-想定
        List<Long> arrayList = new ArrayList<>(map.values()).stream().distinct().collect(Collectors.toList());
        ScenarioListByIdsPara para = new ScenarioListByIdsPara();
        para.setIds(arrayList);
        if (arrayList.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, ScenarioVo> scenarioMap = scenarioFeignClient.listByIds(para)
                .getData()
                .stream()
                .collect(Collectors.toMap(ScenarioVo::getId, e -> e));
        return CommonUtil.toMap(ids, id -> id, id -> {
            Integer setId = configSetMap.get(id);
            Long scenarioId = map.get(setId);
            return scenarioMap.get(scenarioId);
        });
    }

    private String checkName(String checkName, List<String> nameList) {
        String tarName = null;
        for (int i = 0; i < 10000; i++) {
            String name = checkName + "_copy" + (i + 1);

            if (CollectionUtils.isEmpty(nameList)) {
                tarName = name;
                break;
            }
            if (!nameList.contains(name)) {
                tarName = name;
                break;
            }
        }
        if (StringUtils.isEmpty(tarName)) {
            throw new ServiceException("校验当前名字为空");
        }
        return tarName;
    }

    private String copyCheckData(String name) {
        String splitName = null;
        int lastIndexOf = name.lastIndexOf("_");
        if (lastIndexOf != -1) {
            splitName = name.substring(0, lastIndexOf);
        }
        return StringUtils.isEmpty(splitName) ? name : splitName;
    }

}
