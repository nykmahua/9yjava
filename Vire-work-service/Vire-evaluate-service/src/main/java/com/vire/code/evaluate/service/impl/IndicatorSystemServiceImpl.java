package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.entity.dto.WeightItemDto;
import com.vire.code.evaluate.entity.form.IndicatorInfoAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemNodeSaveForm;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.*;
import com.vire.code.evaluate.entity.xml.*;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.IndicatorSystemMapper;
import com.vire.code.evaluate.mapper.IndicatorSystemTaskMapper;
import com.vire.code.evaluate.service.*;
import com.vire.code.evaluate.utils.TreeNodeUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.BaseUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 指标体系表 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IndicatorSystemServiceImpl extends ServiceImpl<IndicatorSystemMapper, IndicatorSystem> implements IIndicatorSystemService {
    @Autowired
    private IIndicatorSystemClassificationService classificationService;
    @Autowired
    private IIndicatorSystemNodeService nodeService;
    @Autowired
    private IIndicatorSystemDataSetConfigService configService;
    @Autowired
    private IndicatorSystemTaskMapper indicatorSystemTaskMapper;
    @Autowired
    private IWeightAllocationService weightAllocationService;
    @Autowired
    private IIndicatorInfoService iIndicatorInfoService;
    @Autowired
    private IDataItemInfoService dataItemInfoService;
    @Autowired
    private IOperatorInfoService operatorInfoService;

    @Override
    public Integer add(IndicatorSystemAddForm para) {

        Long userId = LoginUtil.currentUserId();

        //校验指标体系分类ID是否存在
        boolean exists = classificationService.existsById(para.getClassificationId());
        if (!exists) {
            throw new EeServiceException("指标体系分类不存在");
        }

        Integer count = lambdaQuery().eq(IndicatorSystem::getName, para.getName())
                .eq(IndicatorSystem::getUserId, userId)
                .eq(IndicatorSystem::getClassificationId, para.getClassificationId()).count();
        if (count > 0) {
            throw new EeServiceException("存在同名指标体系");
        }

       /* //检查同名,新建任务中同名指标体系显示问题
        Integer count = lambdaQuery().eq(IndicatorSystem::getName, para.getName()).count();
        if (count > 0) {
            throw new EeServiceException("存在同名指标体系");
        }*/

        //保存数据
        IndicatorSystem entity = new IndicatorSystem();
        BeanUtil.copyProperties(para, entity);
        entity.setUserId(userId);
        save(entity);

        return entity.getId();
    }

    @Override
    public boolean deleteIndicatorSystemById(Integer id) {
        Integer count = indicatorSystemTaskMapper.selectCount(Wrappers.<IndicatorSystemTask>lambdaQuery()
                .eq(IndicatorSystemTask::getSystemId, id));
        if (count > 0) {
            throw new EeServiceException("指标体系已被评估任务使用，不能删除");
        }

        boolean ok = removeById(id);
        if (!ok) {
            throw new EeServiceException("删除失败");
        }
        //删除指标体系关联节点
        nodeService.removeNodesBySystemId(id);
        return true;
    }

    @Override
    public boolean copy(Integer id) {
        //1、查询出树结构，并重新保存
        IndicatorSystem system = getById(id);
        if (system == null) {
            throw new EeServiceException("复制的指标体系不存在");
        }

        //  重新保存到指标体系中
        IndicatorSystem copySystem = BeanUtil.copyProperties(system, IndicatorSystem.class);
        //  重置id，保存一个新的指标体系
        copySystem.setId(null);
        //  重命名
        copySystem.setName(copySystem.getName() + "_copy");
        boolean save = save(copySystem);
        if (!save) {
            throw new EeServiceException("复制失败");
        }

        //2、查询指标体系树结构，并重新保存
        List<IndicatorSystemNode> nodes = nodeService.nodesBySystemId(id);
        if (nodes.size() == 0) {
            //没有节点需要复制
            return true;
        }

        //nodeId -- weightId
        List<Integer> nodeWeightIds = nodes.stream()
                .map(IndicatorSystemNode::getWeightAllocationId)
                .collect(Collectors.toList());
        // 直接重置id，然后重新保存
        //oldNodeId-node
        Map<Integer, IndicatorSystemNode> nodeMap = CommonUtil.toMap(nodes, IndicatorSystemNode::getId);
        //清除id，重新设置指标体系id
        for (IndicatorSystemNode node : nodes) {
            node.setId(null);
            node.setIndicatorSystemId(copySystem.getId());
        }
        //保存到数据库，获得生成的id到实体类
        nodeService.saveBatch(nodes);
        //复制权重
        List<WeightAllocation> weightAllocationList = weightAllocationService.listByIds(nodeWeightIds);
        Map<Integer, WeightAllocation> weightAllocationMap = CommonUtil.toMap(weightAllocationList, WeightAllocation::getId);
        for (WeightAllocation allocation : weightAllocationList) {
            allocation.setId(null);
            String data = allocation.getData();
            List<WeightItemDto> dtoList = JSON.parseArray(data, WeightItemDto.class);
            for (WeightItemDto dto : dtoList) {
                Integer oldNodeId = dto.getNodeId();
                IndicatorSystemNode node = nodeMap.get(oldNodeId);
                //设置新id
                dto.setNodeId(node.getId());
            }
            String newData = JSON.toJSONString(dtoList);
            allocation.setData(newData);
        }
        weightAllocationService.saveBatch(weightAllocationList);

        //第二次保存，更新父级id，权重id
        ArrayList<IndicatorSystemNode> updateParents = new ArrayList<>();
        for (IndicatorSystemNode node : nodes) {
            IndicatorSystemNode updateNode = new IndicatorSystemNode();
            int count = 0;
            //设置权重
            Integer oldWeightId = node.getWeightAllocationId();
            if (oldWeightId != null) {
                WeightAllocation weightAllocation = weightAllocationMap.get(oldWeightId);
                updateNode.setWeightAllocationId(weightAllocation.getId());
                count++;
            }

            //设置父级
            Integer oldParentId = node.getParentId();
            updateNode.setId(node.getId());
            if (oldParentId != null) {
                IndicatorSystemNode parentNode = nodeMap.get(oldParentId);
                updateNode.setParentId(parentNode.getId());
                count++;
            }
            if (count > 0) {
                updateParents.add(updateNode);
            }
        }
        nodeService.updateBatchById(updateParents);

        return true;
    }

    @Override
    public List<IndicatorSystem> getByIndicatorId(Integer indicatorId) {
        List<IndicatorSystemNode> nodeList = nodeService.getNodesByIndicatorId(indicatorId);
        if (nodeList.isEmpty()) {
            return new ArrayList<>();
        }
        //查找指标体系id
        List<Integer> systemIds = nodeList.stream()
                .map(IndicatorSystemNode::getIndicatorSystemId)
                .distinct()
                .collect(Collectors.toList());
        return listByIds(systemIds);
    }

    /**
     * 导出指定体系指标
     *
     * @param id
     * @param response
     */
    @Override
    public void exportXml(Integer id, HttpServletResponse response) {
        IndicatorSystem indicatorSystem = getById(id);
        if (Objects.isNull(indicatorSystem)) {
            throw new ServiceException("指标体系不存在");
        }

        List<IndicatorSystemNode> indicatorSystemNodes = nodeService.getIndicatorSystemNodes(id);
        if (CollectionUtil.isEmpty(indicatorSystemNodes)) {
            throw new ServiceException("当前指标体系无内容");
        }

        List<TreeNode<IndicatorSystemNode>> treeNodes = TreeNodeUtil.toTree(indicatorSystemNodes, IndicatorSystemNode::getId, IndicatorSystemNode::getParentId);
        List<IndicatorSystemNodeExport> indicatorSystemNodeExports = new ArrayList<>();
        List<IndicatorInfoExport> indicatorInfoExports = new ArrayList<>();
        List<OperatorInfoExport> operatorInfoExports = new ArrayList<>();
        constructExportData(treeNodes, indicatorSystemNodeExports, indicatorInfoExports, operatorInfoExports);
        String xmlContent = outputXml(indicatorSystem, indicatorSystemNodeExports, indicatorInfoExports, operatorInfoExports);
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
     *
     * @param indicatorSystemNodeExports
     * @param indicatorInfoExports
     * @param operatorInfoExports
     * @return
     */
    private String outputXml(IndicatorSystem indicatorSystem,
                             List<IndicatorSystemNodeExport> indicatorSystemNodeExports,
                             List<IndicatorInfoExport> indicatorInfoExports,
                             List<OperatorInfoExport> operatorInfoExports) {
        IndicatorSystemExport indicatorSystemExport = new IndicatorSystemExport();
        indicatorSystemExport.setName(indicatorSystem.getName());
        indicatorSystemExport.setDescription(indicatorSystem.getDescription());
        indicatorSystemExport.setRecord(indicatorSystemNodeExports.get(0));
        indicatorSystemExport.setIndicators(indicatorInfoExports);
        indicatorSystemExport.setOperators(operatorInfoExports);

        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(IndicatorSystemExport.class);
            Marshaller marshaller = jaxbContext.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            StringWriter stringWriter = new StringWriter();
            marshaller.marshal(indicatorSystemExport, stringWriter);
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
     * @param indicatorSystemNodeExports
     * @param indicatorInfoExports
     * @param operatorInfoExports
     */
    private void constructExportData(List<TreeNode<IndicatorSystemNode>> treeNodes,
                                     List<IndicatorSystemNodeExport> indicatorSystemNodeExports,
                                     List<IndicatorInfoExport> indicatorInfoExports,
                                     List<OperatorInfoExport> operatorInfoExports) {

        // 获取所有的
        Set<Integer> indicatorIds = new HashSet<>();
        Set<Integer> operationIds = new HashSet<>();
        Set<Integer> weightAllocationIds = new HashSet<>();
        Set<Integer> dataItemIds = new HashSet<>();

        Map<Integer, IndicatorSystemNode> systemNodeMap = new HashMap<>();

        // 获取indicatorIds
        List<TreeNode<IndicatorSystemNode>> targetData = treeNodes;
        while (CollectionUtil.isNotEmpty(targetData)) {
            List<TreeNode<IndicatorSystemNode>> tmpData = new ArrayList<>();

            for (TreeNode<IndicatorSystemNode> treeNode : targetData) {
                tmpData.addAll(treeNode.getChildren());
                IndicatorSystemNode nodeValue = treeNode.getNodeValue();

                indicatorIds.add(nodeValue.getIndicatorId());
                operationIds.add(nodeValue.getOperatorId());
                weightAllocationIds.add(nodeValue.getWeightAllocationId());
                systemNodeMap.put(nodeValue.getId(), nodeValue);
            }
            targetData = tmpData;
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
        copyIndicatorSystemNode(treeNodes, systemNodeMap, indicatorInfoMap, operatorInfoMap, weightAllocationMap, indicatorSystemNodeExports);
    }

    /**
     * 拷贝指标记录数据
     *
     * @param dataList
     * @param indicatorInfoMap
     * @param operatorInfoMap
     * @param weightAllocationMap
     * @param exports
     */
    private void copyIndicatorSystemNode(List<TreeNode<IndicatorSystemNode>> dataList,
                                         Map<Integer, IndicatorSystemNode> systemNodeMap,
                                         Map<Integer, IndicatorInfo> indicatorInfoMap,
                                         Map<Integer, OperatorInfo> operatorInfoMap, Map<Integer, WeightAllocation> weightAllocationMap,
                                         List<IndicatorSystemNodeExport> exports) {
        if (CollectionUtil.isEmpty(dataList)) {
            return;
        }
        for (TreeNode<IndicatorSystemNode> treeNode : dataList) {
            IndicatorSystemNode nodeValue = treeNode.getNodeValue();
            IndicatorSystemNodeExport indicatorSystemNodeExport = new IndicatorSystemNodeExport();
            indicatorSystemNodeExport.from(nodeValue, systemNodeMap, indicatorInfoMap, operatorInfoMap, weightAllocationMap);
            exports.add(indicatorSystemNodeExport);
            indicatorSystemNodeExport.setChildren(new ArrayList<>());
            copyIndicatorSystemNode(treeNode.getChildren(), systemNodeMap, indicatorInfoMap, operatorInfoMap, weightAllocationMap, indicatorSystemNodeExport.getChildren());
        }
    }

    /**
     * 从xml导入一个指标体系
     *
     * @param parentId
     * @param file
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importXml(Integer parentId, MultipartFile file) {
        // 反序列化数据
        // 将数据进行关联得到indicatorOperatorId operatorId weightAllocationId
        IndicatorSystemExport indicatorSystemExport;
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(IndicatorSystemExport.class);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            indicatorSystemExport = (IndicatorSystemExport) unmarshaller.unmarshal(file.getInputStream());
        } catch (Exception exception) {
            log.error("转换xml发生异常", exception);
            throw new ServiceException("转换xml格式异常");
        }
        // 添加指标体系
        Integer indicatorSystemId = tryAddIndicatorSystem(parentId, indicatorSystemExport.getName(), indicatorSystemExport.getDescription());

        // 添加缺失的算子信息
        // key Name
        Map<String, OperatorInfo> operatorInfoMap = new HashMap<>();
        tryAddOperation(indicatorSystemExport.getOperators(), operatorInfoMap);

        // 添加缺失的指标信息
        // key Level+$+Name
        Map<String, IndicatorInfo> indicatorInfoMap = new HashMap<>();
        tryAddIndicator(indicatorSystemExport.getIndicators(), operatorInfoMap, indicatorInfoMap);

        // 添加指标体系的节点信息
        List<IndicatorSystemNode> nodeList = new ArrayList<>();
        tryAddIndicatorSystemNode(Collections.singletonList(indicatorSystemExport.getRecord()), operatorInfoMap, indicatorInfoMap, indicatorSystemId, nodeList);
    }

    @Override
    public void importIndicatorSystem(MultipartFile file) {
        IndicatorClassExportVo exportVo = null;
        try {
            byte[] bytes = file.getBytes();
            exportVo = new ObjectMapper().readValue(bytes, IndicatorClassExportVo.class);
        } catch (Exception e) {
            throw new ServiceException("指标体系文件解析失败");
        }
        importIndicatorSystem(exportVo);
    }

    @Override
    public List<Integer> importIndicatorSystem(IndicatorClassExportVo exportVo) {
        Long userId = LoginUtil.currentUserId();
        if (BaseUtils.isEmpty(exportVo)) {
            throw new ServiceException("指标体系数据不能为空");
        }

        List<IndicatorSystemExportVo> systemVoList = exportVo.getSystemVoList();
        if (CollectionUtil.isEmpty(systemVoList)) {
            throw new ServiceException("指标体系数据不能为空");
        }

        // 添加指标体系分组
        Integer parentId = null;
        List<IndicatorSystemClassification> classifications = classificationService.list(
                new QueryWrapper<IndicatorSystemClassification>().lambda()
                        .eq(IndicatorSystemClassification::getName, exportVo.getClassName())
                        .eq(IndicatorSystemClassification::getUserId, userId)
                        .isNull(IndicatorSystemClassification::getParentId));
        if (CollectionUtil.isNotEmpty(classifications)) {
            parentId = classifications.get(0).getId();
        } else {
            IndicatorSystemClassificationAddForm classificationAddForm = new IndicatorSystemClassificationAddForm();
            classificationAddForm.setName(exportVo.getClassName());
            parentId = classificationService.add(classificationAddForm);
        }
        List<Integer> importedSystemIds = new ArrayList<>();
        for (IndicatorSystemExportVo systemVo : systemVoList) {
            // 添加元数据
            List<DataItemInfo> dataItemInfos = systemVo.getDataItemInfos();
            Map<Integer, Integer> dataItemIdMap = new HashMap<>();
            if (CollectionUtil.isNotEmpty(dataItemInfos)) {
                dataItemInfos.stream().forEach(a -> {
                    List<DataItemInfo> itemInfos = dataItemInfoService.list(new QueryWrapper<DataItemInfo>().lambda().eq(DataItemInfo::getName, a.getName()));
                    if (CollectionUtil.isNotEmpty(itemInfos)) {
                        dataItemIdMap.put(a.getId(), itemInfos.get(0).getId());
                    } else {
                        DataItemInfo info = new DataItemInfo();
                        BeanUtils.copyProperties(a, info);
                        info.setId(null);
                        dataItemInfoService.addDataItemInfo(info);
                        dataItemIdMap.put(a.getId(), info.getId());
                    }
                });
            }

            // 提取算子，如果当前不存在该算子则添加
            List<OperatorInfo> operatorInfoList = systemVo.getOperatorInfos();
            Map<Integer, Integer> operatorIdMap = new HashMap<>();
            for (OperatorInfo operatorInfo : operatorInfoList) {
                List<OperatorInfo> operatorInfos = operatorInfoService.list(new QueryWrapper<OperatorInfo>().lambda().eq(OperatorInfo::getName, operatorInfo.getName()));
                if (CollectionUtil.isNotEmpty(operatorInfos)) {
                    operatorIdMap.put(operatorInfo.getId(), operatorInfos.get(0).getId());
                } else {
                    Integer oldId = operatorInfo.getId();
                    operatorInfo.setId(null);
                    operatorInfoService.save(operatorInfo);
                    operatorIdMap.put(oldId, operatorInfo.getId());
                }
            }

            Map<Integer, List<IndicatorInfoVo>> levelInfoMap = systemVo.getIndicatorInfoVoList().stream().collect(Collectors.groupingBy(IndicatorInfoVo::getLevel));
            Map<Integer, Integer> infoIdMap = new HashMap<>();
            // 添加一级指标
            List<IndicatorInfoVo> levelOneInfos = levelInfoMap.get(1);
            levelOneInfos.stream().forEach(a -> {
                List<IndicatorInfo> list = iIndicatorInfoService.list(new QueryWrapper<IndicatorInfo>().lambda().eq(IndicatorInfo::getName, a.getName()));
                if (CollectionUtil.isNotEmpty(list)) {
                    infoIdMap.put(a.getId(), list.get(0).getId());
                } else {
                    IndicatorInfoAddForm addForm = new IndicatorInfoAddForm();
                    BeanUtil.copyProperties(a, addForm);
                    IndicatorInfo indicatorInfo = iIndicatorInfoService.addIndicator(addForm);
                    infoIdMap.put(a.getId(), indicatorInfo.getId());
                }
            });
            // 添加二级指标
            List<IndicatorInfoVo> levelTwoInfos = levelInfoMap.get(2);
            levelTwoInfos.stream().forEach(a -> {
                List<IndicatorInfo> list = iIndicatorInfoService.list(new QueryWrapper<IndicatorInfo>().lambda().eq(IndicatorInfo::getName, a.getName()));
                if (CollectionUtil.isNotEmpty(list)) {
                    infoIdMap.put(a.getId(), list.get(0).getId());
                } else {
                    IndicatorInfoAddForm addForm = new IndicatorInfoAddForm();
                    BeanUtil.copyProperties(a, addForm);
                    IndicatorInfo indicatorInfo = iIndicatorInfoService.addIndicator(addForm);
                    infoIdMap.put(a.getId(), indicatorInfo.getId());
                }
            });
            // 添加三级指标和指标计算图
            List<IndicatorInfoVo> levelThreeInfos = levelInfoMap.get(3);
            levelThreeInfos.stream().forEach(a -> {
                List<IndicatorInfo> list = iIndicatorInfoService.list(new QueryWrapper<IndicatorInfo>().lambda().eq(IndicatorInfo::getName, a.getName()));
                if (CollectionUtil.isNotEmpty(list)) {
                    infoIdMap.put(a.getId(), list.get(0).getId());
                } else {
                    IndicatorInfoAddForm addForm = new IndicatorInfoAddForm();
                    BeanUtil.copyProperties(a, addForm);
                    // 设置算法图
                    IndicatorInfo.DataBinding dataBinding = addForm.getDataBinding();
                    if (dataBinding != null) {
                        List<IndicatorInfo.DataBinding.Binding> bindings = dataBinding.getBindings();
                        bindings.stream().forEach(b -> {
                            b.setDataItemId(dataItemIdMap.get(b.getDataItemId()));
                        });
                        dataBinding.setBindings(bindings);
                    }
                    addForm.setDataBinding(dataBinding);
                    // 处理算子
                    if (BaseUtils.isNotEmpty(a.getIndicatorOperatorId())) {
                        if (operatorIdMap.containsKey(a.getIndicatorOperatorId())) {
                            addForm.setIndicatorOperatorId(operatorIdMap.get(a.getIndicatorOperatorId()));
                        }
                    }

                    IndicatorInfo indicatorInfo = iIndicatorInfoService.addIndicator(addForm);
                    infoIdMap.put(a.getId(), indicatorInfo.getId());
                }
            });
            // 7.添加指标体系
            IndicatorSystemAddForm systemAddForm = new IndicatorSystemAddForm();
            systemAddForm.setName(systemVo.getName());
            systemAddForm.setClassificationId(parentId);
            Integer systemId = add(systemAddForm);
            importedSystemIds.add(systemId);

            // 8.添加指标图节点
            List<IndicatorSystemNode> systemNodes = systemVo.getSystemNodes();
            Map<Integer, IndicatorSystemNode> systemNodeMap = systemNodes.stream().collect(Collectors.toMap(
                    IndicatorSystemNode::getId, a -> a, (a1, a2) -> a2));
            Map<Integer, List<IndicatorSystemNode>> childNodeMap = systemNodes.stream()
                    .filter(s -> BaseUtils.isNotEmpty(s.getParentId()))
                    .collect(Collectors.groupingBy(IndicatorSystemNode::getParentId));

            Map<Integer, Integer> nodeIdMap = new HashMap<>();
            List<IndicatorSystemNode> rootNodes = systemNodes.stream().filter(s -> BaseUtils.isEmpty(s.getParentId())).collect(Collectors.toList());
            List<IndicatorSystemNode> addNodes = new ArrayList<>();
            for (IndicatorSystemNode rootNode : rootNodes) {
                IndicatorSystemNodeSaveForm nodeSaveForm = new IndicatorSystemNodeSaveForm();
                nodeSaveForm.setIndicatorId(infoIdMap.get(rootNode.getIndicatorId()));
                nodeSaveForm.setIndicatorSystemId(systemId);
                IndicatorSystemNode node = nodeService.saveTreeNode(nodeSaveForm);
                nodeIdMap.put(rootNode.getId(), node.getId());
                addNodes.add(node);
                saveChildrenNodes(rootNode.getId(), node.getId(), childNodeMap, systemId, infoIdMap, nodeIdMap, addNodes);
            }
            // 添加权重表数据
            List<WeightAllocation> weightAllocations = systemVo.getWeightAllocations();
            if (BaseUtils.isEmpty(weightAllocations)) {
                weightAllocations = Collections.emptyList();
            }

            Map<Integer, Integer> weightIdMap = new HashMap<>();
            weightAllocations.stream().forEach(weightAllocation -> {
                String data = weightAllocation.getData();
                List<WeightItemDto> itemDtos = JSON.parseArray(data, WeightItemDto.class);
                itemDtos.stream().forEach(item -> {
                    item.setNodeId(nodeIdMap.get(item.getNodeId()));
                });
                weightAllocation.setData(JSON.toJSONString(itemDtos));
                Integer weightId = weightAllocation.getId();
                weightAllocation.setId(null);
                weightAllocationService.save(weightAllocation);
                weightIdMap.put(weightId, weightAllocation.getId());
            });

            Map<Integer, IndicatorSystemNode> newNodeMap = addNodes.stream().collect(Collectors.toMap(
                    IndicatorSystemNode::getId, a -> a, (a1, a2) -> a2));
            // 修改节点表中的权重ID
            for (Map.Entry<Integer, IndicatorSystemNode> nodeEntry : systemNodeMap.entrySet()) {
                IndicatorSystemNode oldNode = nodeEntry.getValue();
                Integer newNodeId = nodeIdMap.get(nodeEntry.getKey());
                IndicatorSystemNode systemNode = newNodeMap.get(newNodeId);
                if (BaseUtils.isNotEmpty(systemNode)) {
                    systemNode.setName(oldNode.getName());
                    systemNode.setProperties(oldNode.getProperties());
                    if (oldNode.getOperatorId() != null) {
                        Integer newOperatorId = operatorIdMap.get(oldNode.getOperatorId());
                        if (newOperatorId == null) {
                            throw new ServiceException("指标体系节点引用的算子未包含在导入数据中");
                        }
                        systemNode.setOperatorId(newOperatorId);
                    }
                    Integer newWeightId = weightIdMap.get(oldNode.getWeightAllocationId());
                    if (BaseUtils.isNotEmpty(newWeightId)) {
                        systemNode.setWeightAllocationId(newWeightId);
                    }
                    nodeService.updateById(systemNode);
                }
            }
        }
        return importedSystemIds;
    }

    @Override
    public void exportIndicatorSystem(Integer classId, HttpServletResponse response) {
        IndicatorClassExportVo exportVo = new IndicatorClassExportVo();
        IndicatorSystemClassification classification = classificationService.getById(classId);
        List<IndicatorSystem> systems = list(
                new QueryWrapper<IndicatorSystem>().lambda()
                        .eq(IndicatorSystem::getClassificationId, classId));
        exportVo.setClassName(classification.getName());
        List<IndicatorSystemExportVo> systemExportVos = new ArrayList<>();
        for (IndicatorSystem system : systems) {
            systemExportVos.add(exportIndicatorSystemData(system.getId()));
        }

        exportVo.setSystemVoList(systemExportVos);

        String jsonString = JSON.toJSONString(exportVo, SerializerFeature.DisableCircularReferenceDetect);
        try {
            CommonUtil.setHeaderFileName(response, exportVo.getClassName() + ".json");
            IoUtil.copy(new ByteArrayInputStream(jsonString.getBytes(StandardCharsets.UTF_8)), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("文件导出异常", e);
            throw new ServiceException("文件导出异常");
        }
    }

    @Override
    public IndicatorSystemExportVo exportIndicatorSystemData(Integer systemId) {
        IndicatorSystem system = getById(systemId);
        if (system == null) {
            throw new ServiceException("评估模板不存在");
        }

        IndicatorSystemExportVo systemExportVo = new IndicatorSystemExportVo();
        systemExportVo.setName(system.getName());
        List<IndicatorSystemNodeVo> nodeVos = nodeService.nodeVosBySystemId(systemId, Arrays.asList(1, 2, 3));
        List<IndicatorSystemNode> nodeList = new ArrayList<>();
        List<IndicatorInfoVo> infoList = new ArrayList<>();
        List<OperatorInfo> operatorInfos = new ArrayList<>();
        List<Integer> dataItemIds = new ArrayList<>();
        List<WeightAllocation> weightAllocations = new ArrayList<>();
        for (IndicatorSystemNodeVo nodeVo : nodeVos) {
            nodeVo.setOperatorName(nodeService.etDataItemNameById(nodeVo.getOperatorId()));
            IndicatorSystemNode node = new IndicatorSystemNode();
            BeanUtils.copyProperties(nodeVo, node);
            node.setIndicatorId(nodeVo.getIndicatorInfoVo().getId());
            if (BaseUtils.isNotEmpty(nodeVo.getWeightAllocationVo())) {
                node.setWeightAllocationId(nodeVo.getWeightAllocationVo().getId());
            }
            nodeList.add(node);
            infoList.add(nodeVo.getIndicatorInfoVo());

            if (BaseUtils.isNotEmpty(nodeVo.getIndicatorInfoVo().getIndicatorOperatorId())) {
                OperatorInfo operatorInfo = operatorInfoService.getById(nodeVo.getIndicatorInfoVo().getIndicatorOperatorId());
                if (operatorInfo != null) {
                    operatorInfos.add(operatorInfo);
                }
            }
            if (nodeVo.getOperatorId() != null) {
                OperatorInfo nodeOperator = operatorInfoService.getById(nodeVo.getOperatorId());
                if (nodeOperator != null) {
                    operatorInfos.add(nodeOperator);
                }
            }
            IndicatorInfo.DataBinding dataBinding = nodeVo.getIndicatorInfoVo().getDataBinding();
            if (dataBinding != null && CollectionUtil.isNotEmpty(dataBinding.getBindings())) {
                dataBinding.getBindings().forEach(binding -> dataItemIds.add(binding.getDataItemId()));
            }
            WeightAllocationVo weightVo = nodeVo.getWeightAllocationVo();
            if (weightVo != null) {
                WeightAllocation weight = new WeightAllocation();
                BeanUtils.copyProperties(weightVo, weight);
                weight.setData(JSON.toJSONString(weightVo.getDataVo()));
                weightAllocations.add(weight);
            }
        }

        systemExportVo.setSystemNodes(nodeList);
        systemExportVo.setIndicatorInfoVoList(infoList.stream().distinct().collect(Collectors.toList()));
        systemExportVo.setWeightAllocations(weightAllocations.stream().distinct().collect(Collectors.toList()));
        systemExportVo.setOperatorInfos(operatorInfos.stream().distinct().collect(Collectors.toList()));
        if (CollectionUtil.isNotEmpty(dataItemIds)) {
            systemExportVo.setDataItemInfos(dataItemInfoService.listByIds(
                    dataItemIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList())));
        } else {
            systemExportVo.setDataItemInfos(Collections.emptyList());
        }
        return systemExportVo;
    }

    private void saveChildrenNodes(Integer oldParentId, Integer newParentId,
                                   Map<Integer, List<IndicatorSystemNode>> childNodeMap, Integer systemId,
                                   Map<Integer, Integer> infoIdMap, Map<Integer, Integer> nodeIdMap, List<IndicatorSystemNode> addNodes) {
        List<IndicatorSystemNode> nodeList = childNodeMap.get(oldParentId);
        if (CollectionUtil.isNotEmpty(nodeList)) {
            for (IndicatorSystemNode node : nodeList) {
                IndicatorSystemNodeSaveForm nodeSaveForm = new IndicatorSystemNodeSaveForm();
                nodeSaveForm.setIndicatorId(infoIdMap.get(node.getIndicatorId()));
                nodeSaveForm.setIndicatorSystemId(systemId);
                nodeSaveForm.setParentId(newParentId);
                IndicatorSystemNode systemNode = nodeService.saveTreeNode(nodeSaveForm);
                nodeIdMap.put(node.getId(), systemNode.getId());
                addNodes.add(systemNode);
                saveChildrenNodes(node.getId(), systemNode.getId(), childNodeMap, systemId, infoIdMap, nodeIdMap, addNodes);
            }
        }
    }

    private Integer tryAddIndicatorSystem(Integer classificationId, String name, String description) {
        //校验指标体系分类ID是否存在
        boolean exists = classificationService.existsById(classificationId);
        if (!exists) {
            throw new EeServiceException("指标体系分类不存在");
        }
        String targetName = name;
        Integer count = 0;
        for (int i = 0; i < 1000; i++) {
            count = lambdaQuery().eq(IndicatorSystem::getName, targetName)
                    .eq(IndicatorSystem::getClassificationId, classificationId).count();
            if (count <= 0) {
                break;
            } else {
                targetName = name + "_import_" + (i + 1);
            }
        }
        if (count > 0) {
            throw new EeServiceException("存在同名指标体系, " + targetName);
        }

        IndicatorSystem indicatorSystem = new IndicatorSystem();
        indicatorSystem.setClassificationId(classificationId);
        indicatorSystem.setName(targetName);
        indicatorSystem.setDescription(description);
        indicatorSystem.setUserId(LoginUtil.currentUserId());
        save(indicatorSystem);
        return indicatorSystem.getId();
    }

    /**
     * 尝试添加算子信息
     *
     * @param operatorInfoExports
     * @param operatorInfoMap
     */
    private void tryAddOperation(List<OperatorInfoExport> operatorInfoExports, Map<String, OperatorInfo> operatorInfoMap) {
        if (CollectionUtil.isEmpty(operatorInfoExports)) {
            return;
        }
        Set<String> dataItemNameSet = operatorInfoExports.stream().filter(a -> "自定义算子".equals(a.getType())).flatMap(a -> {
            List<FactorInfoExport> factors = a.getFactors();
            return factors.stream().map(FactorInfoExport::getDataItemName);
        }).collect(Collectors.toSet());
        Map<String, Integer> dataItemNameMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(dataItemNameSet)) {
            dataItemNameMap.putAll(dataItemInfoService.list(new LambdaQueryWrapper<DataItemInfo>()
                    .in(DataItemInfo::getName, dataItemNameSet)).stream().collect(Collectors.toMap(DataItemInfo::getName, DataItemInfo::getId, (a1, a2) -> a2)));
        }
        for (OperatorInfoExport export : operatorInfoExports) {
            OperatorInfo operationTmp = export.to(dataItemNameMap);
            String name = operationTmp.getName();
            List<OperatorInfo> list = operatorInfoService.list(new LambdaQueryWrapper<OperatorInfo>()
                    .eq(OperatorInfo::getName, name));
            OperatorInfo targetOperatorInfo = null;
            if (CollectionUtil.isNotEmpty(list)) {
                targetOperatorInfo = list.get(0);
            } else {
                operatorInfoService.save(operationTmp);
                targetOperatorInfo = operationTmp;
            }
            operatorInfoMap.put(targetOperatorInfo.getName(), targetOperatorInfo);
        }
    }

    /**
     * 尝试添加指标信息
     *
     * @param indicatorInfoExports
     * @param operatorInfoMap
     * @param indicatorInfoMap
     */
    private void tryAddIndicator(List<IndicatorInfoExport> indicatorInfoExports, Map<String, OperatorInfo> operatorInfoMap,
                                 Map<String, IndicatorInfo> indicatorInfoMap) {
        if (CollectionUtil.isEmpty(indicatorInfoExports)) {
            return;
        }

        for (IndicatorInfoExport export : indicatorInfoExports) {
            IndicatorInfo indicatorInfo = export.to(operatorInfoMap);
            List<IndicatorInfo> list = iIndicatorInfoService.list(new LambdaQueryWrapper<IndicatorInfo>()
                    .eq(IndicatorInfo::getLevel, indicatorInfo.getLevel())
                    .eq(IndicatorInfo::getName, indicatorInfo.getName()));
            IndicatorInfo targetIndicatorInfo;
            if (CollectionUtil.isNotEmpty(list)) {
                targetIndicatorInfo = list.get(0);
            } else {
                iIndicatorInfoService.save(indicatorInfo);
                targetIndicatorInfo = indicatorInfo;
            }
            indicatorInfoMap.put(targetIndicatorInfo.getLevel() + "$" + targetIndicatorInfo.getName(), targetIndicatorInfo);
        }
    }

    /**
     * 尝试添加指标体系节点信息
     *
     * @param indicatorSystemNodeExports
     * @param operatorInfoMap
     * @param indicatorInfoMap
     */
    private void tryAddIndicatorSystemNode(List<IndicatorSystemNodeExport> indicatorSystemNodeExports,
                                           Map<String, OperatorInfo> operatorInfoMap,
                                           Map<String, IndicatorInfo> indicatorInfoMap, Integer indicatorSystemId, List<IndicatorSystemNode> nodeList) {
        if (CollectionUtil.isEmpty(indicatorSystemNodeExports)) {
            return;
        }

        for (IndicatorSystemNodeExport export : indicatorSystemNodeExports) {
            IndicatorSystemNode indicatorSystemNode = export.to(indicatorSystemId, indicatorInfoMap, operatorInfoMap);
            List<IndicatorSystemNodeExport> children = export.getChildren();
            if (CollectionUtil.isNotEmpty(children)) {
                List<IndicatorSystemNode> childrenNodeList = new ArrayList<>();
                tryAddIndicatorSystemNode(children, operatorInfoMap, indicatorInfoMap, indicatorSystemId, childrenNodeList);
                List<IndicatorSystemNode> updateNodeList = new ArrayList<>(childrenNodeList);
                // 子节点添加后的节点, 处理权重数据
                List<WeightInfoExport> weights = export.getWeights();
                List<WeightItemDto> tmpWeights = new ArrayList<>();
                for (WeightInfoExport weightInfoExport : weights) {
                    WeightItemDto weightItemDto = new WeightItemDto();
                    Double weight = weightInfoExport.getWeight();
                    if (Objects.isNull(weight)) {
                        throw new ServiceException("指标体系非三级指标节点的权重值不能为空");
                    }
                    weightItemDto.setWeight(BigDecimal.valueOf(weight));
                    String nodeName = weightInfoExport.getNodeName();
                    Optional<IndicatorSystemNode> first = childrenNodeList.stream().filter(a -> a.getName().equals(nodeName)).findFirst();
                    if (!first.isPresent()) {
                        throw new ServiceException("指标体系非三级指标节点的下属节点未找到");
                    }
                    weightItemDto.setNodeId(first.get().getId());
                    // 移除
                    childrenNodeList.remove(first.get());
                    tmpWeights.add(weightItemDto);
                }
                WeightAllocation weightAllocation = new WeightAllocation();
                weightAllocation.setType(0);
                weightAllocation.setData(JSON.toJSONString(tmpWeights));
                weightAllocationService.save(weightAllocation);

                indicatorSystemNode.setWeightAllocationId(weightAllocation.getId());
                nodeService.save(indicatorSystemNode);
                nodeList.add(indicatorSystemNode);
                // 给子节点赋值parentId
                updateNodeList.forEach(a -> a.setParentId(indicatorSystemNode.getId()));
                nodeService.updateBatchById(updateNodeList);
            } else {
                // 最后节点
                if (!"三级指标".equals(export.getLevel())) {
                    throw new ServiceException("指标体系树叶子节点非三级指标节点");
                }
                indicatorSystemNode.setWeightAllocationId(null);
                nodeService.save(indicatorSystemNode);
                nodeList.add(indicatorSystemNode);
            }
        }
    }
}
