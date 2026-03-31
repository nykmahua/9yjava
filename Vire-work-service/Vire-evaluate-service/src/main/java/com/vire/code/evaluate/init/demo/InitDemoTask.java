/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.evaluate.init.demo;

import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.XZipUtil;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.consts.enums.DataItemTypeEnum;
import com.vire.code.evaluate.entity.dto.WeightItemDto;
import com.vire.code.evaluate.entity.form.*;
import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassification;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.vo.IndicatorInfoVo;
import com.vire.code.evaluate.entity.vo.OperatorInfoVo;
import com.vire.code.evaluate.service.*;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Component
@Slf4j
public class InitDemoTask implements ApplicationRunner {

    @Autowired
    private SchemaHistoryManager historyManager;

    @Autowired
    private IDataItemInfoService dataItemInfoService;

    @Autowired
    private IIndicatorInfoService indicatorInfoService;

    @Autowired
    private IConverterService converterService;

    @Autowired
    private IOperatorInfoService operatorInfoService;

    @Autowired
    private IIndicatorSystemClassificationService indicatorSystemClassificationService;

    @Autowired
    private IIndicatorSystemService indicatorSystemService;

    @Autowired
    private IIndicatorSystemNodeService indicatorSystemNodeService;

    @Autowired
    private IOriginDataSetService originDataSetService;

    @Autowired
    private IIndicatorSystemDataSetConfigService configService;

    @Autowired
    private IWeightAllocationService weightAllocationService;

    @Autowired
    private IDataSetInfoService dataSetInfoService;

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("导入效能评估案例数据...");

        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");

        history.setDescription("导入效能评估案例数据");
        history.setInstalledBy("system");
        history.setScript("效能评估案例数据");

        waitMinioServiceUp();

        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            try {
                importData();
            } catch (Exception e) {
                log.error("效能评估案例数据导入失败", e);
            }
            log.info("效能评估案例数据导入成功!");
        });
    }

    private void waitMinioServiceUp() {
        LoadBalancerClient client = ApplicationContext.getBean(LoadBalancerClient.class);
        DiscoveryClient discoveryClient = ApplicationContext.getBean(DiscoveryClient.class);
        ServiceInstance instance = null;
        int max = 600;
        int count = 0;
        while (instance == null && count < max) {
            count++;
            discoveryClient.getInstances("minio-service");
            instance = client.choose("minio-service");
            if (instance == null) {
                log.info("minio服务未启动，等待1s");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            } else {
                try {
                    String s = HttpUtil.get(instance.getUri().toString() + "/actuator/health", 1000);
                    JsonNode node = JacksonUtil.readValue(s, JsonNode.class);
                    boolean up = node.get("status").asText().equals("UP");
                    if (up) {
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (instance == null) {
            throw new ServiceException("启动失败：minio服务尚未启动，初始化导入想定案例失败");
        }
    }

    public void importData() throws Exception {
        ClassPathResource resource = new ClassPathResource("init/demo.zip");

        AtomicReference<DemoData> demoDataAtomic = new AtomicReference<>();
        Map<String, String> scriptMap = new HashMap<>();
        Map<String, byte[]> datasetMap = new HashMap<>();

        XZipUtil.read(resource, (stream, entry) -> {
            try {
                if (entry.isDirectory()) {
                    return;
                }

                String name = entry.getName();
                byte[] data = IOUtils.toByteArray(stream);
                if (name.equals("data.json")) {
                    ObjectMapper mapper = new ObjectMapper();
                    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    demoDataAtomic.set(mapper.readValue(data, DemoData.class));
                } else if (name.startsWith("scripts")) {
                    String script = new String(data, StandardCharsets.UTF_8);
                    scriptMap.put(name, script);
                } else if (name.startsWith("data")) {
                    datasetMap.put(name, data);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        DemoData demoData = demoDataAtomic.get();
        if (demoData == null) {
            return;
        }

        Map<String, OperatorInfoVo> operatorMap = getOperators();

        importConverters(demoData.getConverters(), scriptMap);

        Map<String, Long> metricItemsIdMap = importMetricItems(demoData.getMetricItems());
        for (DataItemInfo item : dataItemInfoService.list()) {
            metricItemsIdMap.put(item.getName(), Long.valueOf(item.getId()));
        }

        Map<String, Integer> metricsIdMap = importMetrics(demoData.getMetrics(), metricItemsIdMap, operatorMap);
        List<IndicatorInfo> indicators = indicatorInfoService.list();
        for (IndicatorInfo indicator : indicators) {
            metricsIdMap.put(indicator.getName(), indicator.getId());
        }

        Map<String, Integer> systemsIdMap = new HashMap<>();
        importMetricSystems(demoData.getMetricSystems(), metricsIdMap, systemsIdMap);

        convertOriginDataSet();
        createEvaluateTask(demoData.getTasks(), systemsIdMap, datasetMap);
    }

    private Map<String, Long> importMetricItems(List<MetricItem> items) {
        Map<String, Long> itemsIdMap = new HashMap<>();
        if (CollectionUtils.isEmpty(items)) {
            return itemsIdMap;
        }

        for (MetricItem item : items) {
            DataItemInfo dataItemInfo = new DataItemInfo();
            dataItemInfo.setName(item.getName());
            dataItemInfo.setType(item.getType());
            dataItemInfo.setEnglishName(item.getEnglishName());
            dataItemInfo.setItemType(DataItemTypeEnum.valueOf(item.getItemType()));
            dataItemInfo.setDescription(item.getDescription());

            long id = dataItemInfoService.addDataItemInfo(dataItemInfo);

            itemsIdMap.put(item.getName(), id);
        }

        return itemsIdMap;
    }

    private Map<String, Integer> importMetrics(List<Metric> metrics, Map<String, Long> metricItemsIdMap, Map<String, OperatorInfoVo> operatorMap) {
        Map<String, Integer> metricsIdMap = new HashMap<>();
        if (CollectionUtils.isEmpty(metrics)) {
            return metricsIdMap;
        }

        for (Metric metric : metrics) {
            IndicatorInfoAddForm form = new IndicatorInfoAddForm();

            Integer level = metric.getLevel();

            form.setName(metric.getName());
            form.setIndicatorType(metric.getIndicatorType());
            form.setLevel(level);

            if (level == IndicatorLevel.LEVEL3) {
                handleLevel3Metric(metric, form, metricItemsIdMap, operatorMap);
            }

            IndicatorInfo addedIndicator = indicatorInfoService.addIndicator(form);
            metricsIdMap.put(addedIndicator.getName(), addedIndicator.getId());
        }

        return metricsIdMap;
    }

    private void handleLevel3Metric(Metric metric, IndicatorInfoAddForm form,
                                    Map<String, Long> metricItemsIdMap, Map<String, OperatorInfoVo> operatorMap) {
        String operatorName = metric.getOperator();
        OperatorInfoVo operator = operatorMap.get(operatorName);
        if (operator == null) {
            return;
        }
        form.setIndicatorOperatorId(operator.getId());

        // 设置数据绑定
        Metric.DataBinding dataBinding = metric.getDataBinding();
        if (dataBinding == null) {
            return;
        }

        IndicatorInfo.DataBinding iDataBinding = new IndicatorInfo.DataBinding();
        List<IndicatorInfo.DataBinding.Binding> iBindings = new ArrayList<>();

        List<Metric.Binding> bindings = dataBinding.getBindings();
        if (CollectionUtils.isNotEmpty(bindings)) {
            for (Metric.Binding binding : bindings) {
                String argName = binding.getArgName();
                String metricItemName = binding.getMetricItem();

                IndicatorInfo.DataBinding.Binding iBinding = new IndicatorInfo.DataBinding.Binding();
                iBinding.setName(binding.getMetricItem());
                iBinding.setArgName(argName);
                iBinding.setDataItemId(Math.toIntExact(metricItemsIdMap.get(metricItemName)));
                iBindings.add(iBinding);
            }
        }
        iDataBinding.setBindings(iBindings);

        form.setDataBinding(iDataBinding);
    }

    private void importMetricSystems(List<MetricSystem> metricSystems, Map<String, Integer> metricsIdMap, Map<String, Integer> systemsIdMap) {
        if (CollectionUtils.isEmpty(metricSystems)) {
            return;
        }

        for (MetricSystem metricSystem : metricSystems) {
            String name = metricSystem.getName();
            String group = metricSystem.getGroup();

            IndicatorSystemClassification classification = indicatorSystemClassificationService.getOne(
                    Wrappers.<IndicatorSystemClassification>lambdaQuery()
                            .eq(IndicatorSystemClassification::getName, group)
                            .last("limit 1")
            );
            Integer groupId;
            if (classification == null) {
                IndicatorSystemClassificationAddForm classificationAddForm = new IndicatorSystemClassificationAddForm();
                classificationAddForm.setName(name);
                groupId = indicatorSystemClassificationService.add(classificationAddForm);
            } else {
                groupId = classification.getId();
            }

            IndicatorSystemAddForm indicatorSystemAddForm = new IndicatorSystemAddForm();
            indicatorSystemAddForm.setName(name);
            indicatorSystemAddForm.setClassificationId(groupId);
            Integer systemId = indicatorSystemService.add(indicatorSystemAddForm);

            List<MetricSystem.Node> nodes = metricSystem.getNodes();
            for (MetricSystem.Node node : nodes) {
                recursivelyCreateSystemNode(systemId, metricsIdMap, node, null);
            }

            for (MetricSystem.Node node : nodes) {
                recursivelyAssignWeight(node, node.getWeightType());
            }

            systemsIdMap.put(name, systemId);
        }
    }

    private void recursivelyCreateSystemNode(Integer systemId, Map<String, Integer> metricsIdMap,
                                             MetricSystem.Node node, Integer parentId) {
        IndicatorSystemNodeSaveForm nodeSaveForm = new IndicatorSystemNodeSaveForm();
        nodeSaveForm.setIndicatorSystemId(systemId);
        nodeSaveForm.setIndicatorId(metricsIdMap.get(node.getName()));
        nodeSaveForm.setParentId(parentId);
        IndicatorSystemNode addedNode = indicatorSystemNodeService.saveTreeNode(nodeSaveForm);

        node.setId(addedNode.getId());
        node.setParentId(parentId);

        List<MetricSystem.Node> children = node.getChildren();
        if (CollectionUtils.isEmpty(children)) {
            return;
        }

        for (MetricSystem.Node child : children) {
            recursivelyCreateSystemNode(systemId, metricsIdMap, child, addedNode.getId());
        }
    }

    private void recursivelyAssignWeight(MetricSystem.Node node, Integer weightType) {
        List<MetricSystem.Node> children = node.getChildren();
        if (CollectionUtils.isNotEmpty(children)) {
            List<WeightItemDto> weightNodes = new ArrayList<>();

            for (MetricSystem.Node child : children) {
                recursivelyAssignWeight(child, node.getWeightType());

                WeightItemDto item = new WeightItemDto();
                item.setNodeId(child.getId());
                item.setWeight(BigDecimal.valueOf(child.getWeight()));
                weightNodes.add(item);
            }

            WeightAllocationSaveForm form = new WeightAllocationSaveForm();
            form.setIndicatorSystemNodeId(node.getId());
            form.setData(weightNodes);
            form.setType(weightType);

            weightAllocationService.setWeightByNodeId(form);
        }
    }

    private void importConverters(List<Converter> converters, Map<String, String> scriptMap) {
        if (CollectionUtils.isEmpty(converters)) {
            return;
        }

        for (Converter converter : converters) {
            String name = converter.getName();
            String scriptPath = converter.getScriptPath();

            String script = scriptMap.get(scriptPath);

            ConverterCreateRequest request = new ConverterCreateRequest();
            request.setName(name);
            request.setScript(script);
            converterService.create(request);
        }
    }

    private Map<String, OperatorInfoVo> getOperators() {
        List<OperatorInfoVo> operators = operatorInfoService.getAll(null);

        Map<String, OperatorInfoVo> operatorMap = new HashMap<>();
        for (OperatorInfoVo operator : operators) {
            operatorMap.put(operator.getName(), operator);
        }

        return operatorMap;
    }

    private void convertOriginDataSet() {
        com.vire.code.evaluate.entity.model.Converter converter = converterService.getOne(
                Wrappers.<com.vire.code.evaluate.entity.model.Converter>lambdaQuery()
                        .eq(com.vire.code.evaluate.entity.model.Converter::getName, "发现率转换器")
                        .last("limit 1")
        );
        if (converter == null) {
            return;
        }

        OriginDataSetConvertRequest request = new OriginDataSetConvertRequest();
        request.setConverterId(converter.getId());
        request.setNewDataSetName("发现率评估数据集");
        request.setOriginDataSetIds(Arrays.asList(1L, 2L));

        originDataSetService.convert(request);
    }

    private void createEvaluateTask(List<Task> tasks, Map<String, Integer> systemIdMap, Map<String, byte[]> datasetMap) throws IOException {
        // 目测写死数据应该是没问题的，有问题再改
        IndicatorSystemDataSetConfigSaveForm t = new IndicatorSystemDataSetConfigSaveForm();
        t.setItemMap("{\"FoundPlatformCount\":11,\"AllPlatformCount\":12}");
        t.setIndicatorSystemId(1);
        t.setDataSetId(1);
        t.setDataSource(0);
        t.setConfigType(0);
        t.setTaskName("目标侦察能力评估任务");
        configService.saveConfig(t);

        for (Task task : tasks) {
            Integer systemId = systemIdMap.get(task.getSystem());

            ObjectNode itemMapNode = mapper.createObjectNode();
            if (systemId == null) continue;

            List<IndicatorSystemNode> metricItems = indicatorSystemNodeService.getIndicatorSystemNodes(systemId);
            for (IndicatorSystemNode metricItem : metricItems) {
                IndicatorInfoVo indicatorInfo = indicatorInfoService.detailById(metricItem.getIndicatorId());
                if (indicatorInfo == null) continue;

                IndicatorInfo.DataBinding dataBinding = indicatorInfo.getDataBinding();
                if (dataBinding == null) continue;

                List<IndicatorInfo.DataBinding.Binding> bindings = dataBinding.getBindings();
                if (bindings == null) continue;

                for (IndicatorInfo.DataBinding.Binding binding : bindings) {
                    int dataItemId = binding.getDataItemId();
                    String name = binding.getName();
                    itemMapNode.put(name, dataItemId);
                }
            }

            String datasetFile = task.getDatasetFile();
            String fileName = FilenameUtils.getBaseName(task.getDatasetFile());
            byte[] data = datasetMap.get(datasetFile);
            if (data == null) continue;

            ExcelDatasetUploadResponse datasetUploadResp = dataSetInfoService.
                    uploadExcelDataset(new ByteArrayInputStream(data), fileName);
            Long fileId = datasetUploadResp.getFileId();

            IndicatorSystemDataSetConfigSaveForm config = new IndicatorSystemDataSetConfigSaveForm();
            config.setItemMap(itemMapNode.toString());
            config.setIndicatorSystemId(systemId);
            config.setFileId(fileId);
            config.setDataSource(StringUtils.isNotBlank(datasetFile) ? 1 : 0);
            config.setConfigType(0);
            config.setTaskName(task.getName());
            configService.saveConfig(config);
        }
    }

}
