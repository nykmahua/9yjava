package com.vire.code.evaluate.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReadConfig;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.common.ResultPage;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.evaluate.consts.DataInfoSourceType;
import com.vire.code.evaluate.consts.enums.CsvItemMappingEnum;
import com.vire.code.evaluate.consts.enums.DataItemTypeEnum;
import com.vire.code.evaluate.entity.excel.EvaluateDataImport;
import com.vire.code.evaluate.entity.form.IndicatorDataRelationAddForm;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.DataItemInfoVo;
import com.vire.code.evaluate.entity.vo.EvaluateDataVo;
import com.vire.code.evaluate.entity.vo.IndicatorSystemNodeVo;
import com.vire.code.evaluate.entity.vo.ModuleVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.IndicatorDataRelationMapper;
import com.vire.code.evaluate.service.*;
import com.vire.code.evaluate.utils.EvtParseUtil;
import com.vire.code.utils.BaseUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 指标-评估数据关联 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IndicatorDataRelationServiceImpl extends ServiceImpl<IndicatorDataRelationMapper, IndicatorDataRelation> implements IIndicatorDataRelationService {
    @Autowired
    private IIndicatorSystemDataSetConfigService configService;
    @Autowired
    private IIndicatorSystemNodeService nodeService;
    @Autowired
    private IEvaluationDataInfoService dataInfoService;
    @Autowired
    private IEvaluationDataService dataService;
    @Autowired
    private IDataItemInfoService itemInfoService;

    @Override
    public void saveRelation(IndicatorDataRelationAddForm addForm) {
        int level = nodeService.getNodeIndicatorLevel(addForm.getIndicatorNodeId());
        if (level != 3) {
            throw new EeServiceException("节点必须是三级指标");
        }

        //保存平台
        List<String> modulePaths = addForm.getModulePaths();
        if (modulePaths.size() == 0) {
            return;
        }

        //遍历
        Integer configId = addForm.getConfigId();

        IndicatorSystemDataSetConfig config = configService.getById(configId);

        LambdaQueryWrapper<EvaluationDataInfo> wrapper = new LambdaQueryWrapper<EvaluationDataInfo>()
                .in(EvaluationDataInfo::getModulePath, modulePaths)
                .eq(EvaluationDataInfo::getDataSetId, config.getDataSetId())
                .eq(EvaluationDataInfo::getSourceType, DataInfoSourceType.MODULE);
        List<EvaluationDataInfo> dataInfoList = dataInfoService.list(wrapper);

//        //查询节点数据项id
//        OperatorInfoDto operatorInfoDto = nodeService.getNodeIndicatorOperator(addForm.getIndicatorNodeId());
//        List<Integer> itemIds = OperatorUtil.getItemIds(operatorInfoDto.getData());

        //删除节点之前的关联关系
        LambdaQueryWrapper<IndicatorDataRelation> removeWrapper = new LambdaQueryWrapper<IndicatorDataRelation>()
                .eq(IndicatorDataRelation::getIndicatorNodeId, addForm.getIndicatorNodeId());
        remove(removeWrapper);

        //将所有数据信息关联到节点
        List<IndicatorDataRelation> relations = dataInfoList.stream().map(e -> {
            IndicatorDataRelation relation = new IndicatorDataRelation();
            relation.setDataId(e.getId());
            relation.setConfigId(configId);
            relation.setIndicatorNodeId(addForm.getIndicatorNodeId());
            return relation;
        }).collect(Collectors.toList());
        saveBatch(relations);

        //验证是否缺少数据项
        verifyDataItem(addForm);
    }

    /**
     * 验证绑定数据是否缺少数据项
     */
    private void verifyDataItem(IndicatorDataRelationAddForm addForm) {
        IndicatorSystemDataSetConfig config = configService.getById(addForm.getConfigId());
        List<DataItemInfoVo> operatorDataItems = nodeService.getOperatorDataItems(addForm.getIndicatorNodeId());

        List<EvaluationDataInfo> nodeRelatedDataInfos = nodeService.getNodeRelatedDataInfos(addForm.getIndicatorNodeId(), addForm.getConfigId());
        // 动态数据项, 从EE_EVALUATE_DATA_INFO表获取
        List<DataItemInfoVo> dynamicDataItems = operatorDataItems.stream().filter(a -> DataItemTypeEnum.DYNAMIC.equals(a.getItemType())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(dynamicDataItems)) {
            // relatedItemIds获取当前任务下的指定节点拥有的数据项, 该数据项是动态数据项
            List<Integer> relatedDataItemIds = nodeRelatedDataInfos
                    .stream()
                    .map(EvaluationDataInfo::getDataItemId)
                    .distinct()
                    .collect(Collectors.toList());
            for (DataItemInfoVo itemInfoVo : dynamicDataItems) {
                boolean contains = relatedDataItemIds.contains(itemInfoVo.getId());
                if (!contains) {
                    throw new EeServiceException("绑定的数据中，缺少数据项: " + itemInfoVo.getName());
                }
            }
        }

        // 静态数据项, 静态数据项从EE_EVALUATE_FILE_DATA表和EE_EVALUATE_DATA_INFO表(外部导入数据)里获取
        List<DataItemInfoVo> staticDataItems = operatorDataItems.stream().filter(a -> DataItemTypeEnum.DYNAMIC.equals(a.getItemType())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(staticDataItems)) {
            List<String> existDataItems = nodeService.getNodeRelatedFileDataInfos(config.getDataSetId()).stream()
                    .map(EvaluationFileData::getItemName).distinct().collect(Collectors.toList());
            existDataItems.addAll(nodeRelatedDataInfos.stream()
                    .map(EvaluationDataInfo::getName)
                    .distinct()
                    .collect(Collectors.toList()));
            existDataItems = existDataItems.stream().distinct().collect(Collectors.toList());
            for (DataItemInfoVo itemInfoVo : staticDataItems) {
                boolean contains = existDataItems.contains(itemInfoVo.getName());
                if (!contains) {
                    throw new EeServiceException("绑定的数据中，缺少数据项: " + itemInfoVo.getName());
                }
            }
        }
    }

    @Override
    public List<ModuleVo> queryNodeModules(Integer configId, Integer nodeId) {
        LambdaQueryWrapper<IndicatorDataRelation> wrapper = new LambdaQueryWrapper<IndicatorDataRelation>()
                .eq(IndicatorDataRelation::getIndicatorNodeId, nodeId)
                .eq(IndicatorDataRelation::getConfigId, configId);
        List<IndicatorDataRelation> relationList = list(wrapper);
        if (relationList.size() == 0) {
            return new ArrayList<>();
        }
        List<Integer> dataIds = relationList.stream().map(IndicatorDataRelation::getDataId).collect(Collectors.toList());
        List<EvaluationDataInfo> dataInfoList = dataInfoService.listByIds(dataIds);
        List<String> modulePaths = dataInfoList.stream()
                .map(EvaluationDataInfo::getModulePath)
                .distinct()
                .collect(Collectors.toList());

        return modulePaths.stream().map(modulePath -> {
            ModuleVo vo = new ModuleVo();
            vo.setModulePath(modulePath);
            String[] split = modulePath.split(">", 2);
            vo.setPlatformName(split[0]);
            vo.setName(split[split.length - 1]);
            return vo;
        }).collect(Collectors.toList());

    }

    @Override
    public List<EvaluationDataInfo> getDataInfoByNodeIdAndConfigId(Integer nodeId, Integer configId) {
        List<IndicatorDataRelation> relations = lambdaQuery().eq(IndicatorDataRelation::getIndicatorNodeId, nodeId)
                .eq(IndicatorDataRelation::getConfigId, configId)
                .select(IndicatorDataRelation::getDataId)
                .list();
        List<Integer> dataInfoIds = relations.stream().map(IndicatorDataRelation::getDataId).collect(Collectors.toList());
        if (dataInfoIds.isEmpty()) {
            return new ArrayList<>();
        }
        return dataInfoService.listByIds(dataInfoIds);
    }

    @Override
    public List<EvaluateDataImport> importEvaluateDataByExcel(Integer configId, Integer nodeId, MultipartFile file) throws Exception {
        List<EvaluateDataImport> importList = ExcelUtil.importExcelToObject(file.getInputStream(), 0, 1, EvaluateDataImport.class);
        //按数据项分组，方便写入数据
        Map<String, List<EvaluateDataImport>> itemNameGroup = importList.stream().collect(Collectors.groupingBy(EvaluateDataImport::getDataItemName));

        //查询数据项
        List<DataItemInfo> dataItemInfoList = itemInfoService.lambdaQuery().in(DataItemInfo::getName, itemNameGroup.keySet()).list();
        Map<String, DataItemInfo> itemInfoMap = dataItemInfoList.stream().collect(Collectors.toMap(DataItemInfo::getName, e -> e));

        //查询到数据集
        IndicatorSystemDataSetConfig config = configService.getById(configId);

        //删除所有旧数据
        List<IndicatorDataRelation> oldRelationList = lambdaQuery().eq(IndicatorDataRelation::getIndicatorNodeId, nodeId)
                .eq(IndicatorDataRelation::getConfigId, configId)
                .list();
        lambdaUpdate().eq(IndicatorDataRelation::getIndicatorNodeId, nodeId)
                .eq(IndicatorDataRelation::getConfigId, configId)
                .remove();
        List<Integer> oldDataInfoIds = oldRelationList.stream().map(IndicatorDataRelation::getDataId).collect(Collectors.toList());
        if (!oldDataInfoIds.isEmpty()) {
            dataInfoService.removeByIds(oldDataInfoIds);
            dataService.lambdaUpdate().in(EvaluationData::getEvaluationDataId, oldDataInfoIds).remove();
        }

        itemNameGroup.forEach((itemName, data) -> {
            //向数据集中写入数据信息
            EvaluationDataInfo dataInfo = new EvaluationDataInfo();
            dataInfo.setName(itemName);
            DataItemInfo info = itemInfoMap.get(itemName);
            dataInfo.setDataItemId(info.getId());
            //导入数据，没有模型信息
//            dataInfo.setModulePath();
            dataInfo.setSourceType(DataInfoSourceType.EXTERNAL);
            dataInfo.setDataSetId(config.getDataSetId());
            dataInfoService.save(dataInfo);
            //写入关联信息
            IndicatorDataRelation dataRelation = new IndicatorDataRelation();
            dataRelation.setConfigId(configId);
            dataRelation.setDataId(dataInfo.getId());
            dataRelation.setIndicatorNodeId(nodeId);
            save(dataRelation);

            //写入数据表
            List<EvaluationData> dataList = data.stream().map(e -> {
                EvaluationData evaluationData = new EvaluationData();
                evaluationData.setEvaluationDataId(dataInfo.getId());
                evaluationData.setTime(e.getTime());
                evaluationData.setData(e.getValue());
                return evaluationData;
            }).collect(Collectors.toList());
            dataService.saveBatch(dataList);
        });


        return importList;
    }

    /**
     * 将指定file的数据项数据导入到指定dataSet里, 并与指定体系中的三级指标产生关联
     *
     * @param configId
     * @param is
     * @return
     * @throws Exception
     */
    @Override
    public List<EvaluateDataImport> importEvaluateDataByExcel(Integer configId, Map<String, Integer> itemMap, InputStream is, Integer importFlag) throws Exception {
        List<EvaluateDataImport> importList = new ArrayList<>();
        boolean csv = BaseUtils.isNotEmpty(importFlag) && importFlag != 0;
        if (csv) {
            importList.addAll(readEvaluateDataFromCsv(is));
        } else {
            EasyExcel.read(is, EvaluateDataImport.class, new ReadListener<EvaluateDataImport>() {
                @Override
                public void invoke(EvaluateDataImport evaluateDataImport, AnalysisContext analysisContext) {
                    importList.add(evaluateDataImport);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext analysisContext) {

                }
            }).excelType(ExcelTypeEnum.XLSX).sheet(0).doRead();
        }

        // C++没有某项数据时不会写入文件。效能评估校验要求数据项存在，因此缺失项按100分参与计算。
        Set<String> itemNames = importList.stream()
                .map(EvaluateDataImport::getDataItemName)
                .map(CsvItemMappingEnum::normalizeKey)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<String> keys = CsvItemMappingEnum.getKeys();
        for (String key : keys) {
            String normalizedKey = CsvItemMappingEnum.normalizeKey(key);
            if (itemNames.add(normalizedKey)) {
                EvaluateDataImport anImport = new EvaluateDataImport();
                anImport.setDataItemName(key);
                anImport.setTime(0D);
                anImport.setValue(100D);
                importList.add(anImport);
            }
        }

        // 按小写字段名分组，兼容C++输出字段大小写不规范的情况。
        Map<String, List<EvaluateDataImport>> itemNameGroup = importList.stream()
                .filter(item -> StringUtils.isNotBlank(item.getDataItemName()))
                .collect(Collectors.groupingBy(
                        item -> CsvItemMappingEnum.normalizeKey(item.getDataItemName()),
                        LinkedHashMap::new,
                        Collectors.toList()));

        Map<String, DataItemInfo> itemInfoMap = null;
        if (itemMap == null) {
            //查询数据项
            List<DataItemInfo> dataItemInfoList = itemInfoService.lambdaQuery().in(DataItemInfo::getName, itemNameGroup.keySet()).list();
            itemInfoMap = dataItemInfoList.stream().collect(Collectors.toMap(DataItemInfo::getName, e -> e));
        }

        //查询到数据集
        IndicatorSystemDataSetConfig config = configService.getById(configId);
        // 先获取指定指标体系的所有三级指标
        List<Integer> nodeIds = nodeService.nodeVosBySystemId(config.getIndicatorSystemId(), Collections.singletonList(3))
                .stream().map(IndicatorSystemNodeVo::getId).collect(Collectors.toList());

        //删除所有旧数据
        List<IndicatorDataRelation> oldRelationList = lambdaQuery()
                .eq(IndicatorDataRelation::getConfigId, configId)
                .list();
        lambdaUpdate().eq(IndicatorDataRelation::getConfigId, configId)
                .remove();
        List<Integer> oldDataInfoIds = oldRelationList.stream().map(IndicatorDataRelation::getDataId).collect(Collectors.toList());
        if (!oldDataInfoIds.isEmpty()) {
            dataInfoService.removeByIds(oldDataInfoIds);
            dataService.lambdaUpdate().in(EvaluationData::getEvaluationDataId, oldDataInfoIds).remove();
        }

        for (String itemName : itemNameGroup.keySet()) {
            //向数据集中写入数据信息
            EvaluationDataInfo dataInfo = new EvaluationDataInfo();
            dataInfo.setName(CsvItemMappingEnum.getCanonicalKey(itemName));

            if (itemInfoMap != null) {
                DataItemInfo info = itemInfoMap.get(itemName);
                if (info == null) {
                    continue;
                }
                dataInfo.setDataItemId(info.getId());
            } else {
                Integer itemId = itemMap.get(itemName);
                if (itemId == null) {
                    continue;
                }
                dataInfo.setDataItemId(itemId);
            }

            //导入数据，没有模型信息
//            dataInfo.setModulePath();
            dataInfo.setSourceType(DataInfoSourceType.EXTERNAL);
            dataInfo.setDataSetId(config.getDataSetId());
            dataInfoService.save(dataInfo);

            if (CollectionUtil.isNotEmpty(nodeIds)) {
                for (Integer nodeId : nodeIds) {
                    //写入关联信息
                    IndicatorDataRelation dataRelation = new IndicatorDataRelation();
                    dataRelation.setConfigId(configId);
                    dataRelation.setDataId(dataInfo.getId());
                    dataRelation.setIndicatorNodeId(nodeId);
                    save(dataRelation);
                }
            }

            List<EvaluateDataImport> data = itemNameGroup.get(itemName);
            if (data == null || data.isEmpty()) {
                continue;
            }

            //写入数据表
            List<EvaluationData> dataList = data.stream().map(e -> {
                EvaluationData evaluationData = new EvaluationData();
                evaluationData.setEvaluationDataId(dataInfo.getId());
                evaluationData.setTime(e.getTime());
                evaluationData.setData(e.getValue());
                return evaluationData;
            }).collect(Collectors.toList());
            dataService.saveBatch(dataList);
        }

        return importList;
    }

    private List<EvaluateDataImport> readEvaluateDataFromCsv(InputStream is) {
        CsvReadConfig csvReadConfig = CsvReadConfig.defaultConfig().setHeaderLineNo(0);
        CsvData csvData = CsvUtil.getReader(csvReadConfig)
                .read(new InputStreamReader(is, StandardCharsets.UTF_8));
        List<EvaluateDataImport> importList = new ArrayList<>();
        int rowNumber = 1;
        for (CsvRow row : csvData.getRows()) {
            rowNumber++;
            List<String> values = row.getRawList();
            if (CollectionUtil.isEmpty(values) || values.stream().allMatch(StringUtils::isBlank)) {
                continue;
            }
            if (isOperationSectionMarker(values)) {
                continue;
            }
            if (values.size() < 3) {
                throw new EeServiceException("评估数据CSV第" + rowNumber + "行字段数量不足");
            }

            EvaluateDataImport evaluateDataImport = new EvaluateDataImport();
            evaluateDataImport.setDataItemName(StringUtils.trim(values.get(0)));
            try {
                evaluateDataImport.setTime(Double.parseDouble(StringUtils.trim(values.get(1))));
                evaluateDataImport.setValue(Double.parseDouble(StringUtils.trim(values.get(2))));
            } catch (NumberFormatException e) {
                throw new EeServiceException("评估数据CSV第" + rowNumber + "行的时间或值不是数字");
            }
            importList.add(evaluateDataImport);
        }
        return importList;
    }

    private boolean isOperationSectionMarker(List<String> values) {
        if (values.size() < 3) {
            return false;
        }
        String marker = StringUtils.trim(values.get(0));
        if (!(StringUtils.equalsIgnoreCase(marker, "TRUE")
                || StringUtils.equalsIgnoreCase(marker, "FALSE")
                || StringUtils.equalsIgnoreCase(marker, "All"))) {
            return false;
        }
        return StringUtils.equalsIgnoreCase(marker, StringUtils.trim(values.get(1)))
                && StringUtils.equalsIgnoreCase(marker, StringUtils.trim(values.get(2)));
    }


    @Override
    public ResultPage<EvaluateDataImport> queryNodeExternalData(Integer configId, Integer nodeId, Integer pageNum, Integer pageSize) {
        Page<EvaluationData> dataPage = new Page<>(pageNum, pageSize);
        List<IndicatorDataRelation> relationList = lambdaQuery().eq(IndicatorDataRelation::getConfigId, configId)
                .eq(IndicatorDataRelation::getIndicatorNodeId, nodeId)
                .list();

        if (relationList.isEmpty()) {
            return ResultPage.fromPage(dataPage, (e -> null));
        }
        //查询关联的数据信息
        List<Integer> dataIdList = relationList.stream().map(IndicatorDataRelation::getDataId).collect(Collectors.toList());

        Map<Integer, EvaluationDataInfo> dataInfoMap = CommonUtil.toMap(dataInfoService.listByIds(dataIdList), EvaluationDataInfo::getId);
        //关联数据
        LambdaQueryWrapper<EvaluationData> wrapper = new LambdaQueryWrapper<EvaluationData>()
                .in(EvaluationData::getEvaluationDataId, dataIdList)
                .orderByAsc(EvaluationData::getEvaluationDataId);
        Page<EvaluationData> page = dataService.page(dataPage, wrapper);

        Function<EvaluationData, EvaluateDataImport> resultMapper = (e) -> {
            EvaluateDataImport dataImport = new EvaluateDataImport();
            EvaluationDataInfo info = dataInfoMap.get(e.getEvaluationDataId());
            if (info != null) {
                dataImport.setDataItemName(info.getName());
            }
            dataImport.setTime(e.getTime());
            dataImport.setValue(e.getData());
            return dataImport;
        };
        return ResultPage.fromPage(page, resultMapper);
    }

    private static final String[] WEAPON_EVENTS = new String[]{"WEAPON_FIRED", "WEAPON_HIT", "WEAPON_MISSED"};

    private static final Pattern TARGET_KEY_PATTERN = Pattern.compile("Target_\\d*?");

    @Override
    public void covertEvtToExcel(InputStream is, OutputStream os) throws IOException {
        List<EvtParseUtil.EvtObject> events = EvtParseUtil.parseEvtFile(is);

        List<EvaluateDataVo> evaluateData = new ArrayList<>();
        events.stream().filter(e -> StringUtils.equalsAnyIgnoreCase(e.getPlatform(), WEAPON_EVENTS)).forEach(e -> {
            List<EvtParseUtil.EvtRow> rows = e.getRows();
            if (StringUtils.equalsAnyIgnoreCase(e.getPlatform(), "WEAPON_MISSED")) {
                EvtParseUtil.EvtRow missDistanceRow = rows.get(6);
                if (missDistanceRow != null) {
                    String missDistanceStr = EvtParseUtil.getContent(missDistanceRow.getString("Miss_Distance"));
                    String[] missDistanceStrList = StringUtils.split(missDistanceStr, " ");
                    if (missDistanceStrList.length > 0) {
                        double missDistance = Double.parseDouble(missDistanceStrList[0]);
                        EvaluateDataVo headingData = new EvaluateDataVo();
                        headingData.setName("失准距离(m)");
                        headingData.setValue(Double.toString(missDistance));
                        headingData.setTime(Double.toString(EvtParseUtil.convertTimeToSeconds(e.getTime())));
                        evaluateData.add(headingData);
                    }
                }
            }

            for (EvtParseUtil.EvtRow row : rows) {
                for (String key : row.keySet()) {
                    if (TARGET_KEY_PATTERN.matcher(key).matches()) {
                        JSONObject target = row.getJSONObject(key);
                        String heading = EvtParseUtil.getContent(target.getString("Heading"));
                        heading = StringUtils.split(heading, " ")[0];
                        EvaluateDataVo headingData = new EvaluateDataVo();
                        headingData.setName("航向(deg)");
                        headingData.setValue(heading);
                        headingData.setTime(Double.toString(EvtParseUtil.convertTimeToSeconds(e.getTime())));
                        evaluateData.add(headingData);
                    }
                }
            }
        });

        ClassPathResource templateResource = new ClassPathResource("templates/excel/evaluate_data_template.xlsx");
        ExcelUtil.exportDescriptionExcelNoConfig(os, evaluateData, templateResource.getInputStream());
    }

}
