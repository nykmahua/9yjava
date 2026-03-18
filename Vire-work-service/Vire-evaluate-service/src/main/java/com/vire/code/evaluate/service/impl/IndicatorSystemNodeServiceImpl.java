package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.evaluate.config.ConfigValue;
import com.vire.code.evaluate.consts.IndicatorDefault;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.consts.WeightAllocationType;
import com.vire.code.evaluate.consts.enums.CorrelationEnum;
import com.vire.code.evaluate.consts.enums.DataTypeEnum;
import com.vire.code.evaluate.entity.dto.*;
import com.vire.code.evaluate.entity.excel.SystemNodeImport;
import com.vire.code.evaluate.entity.form.IndicatorInfoAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemNodeSaveForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemNodeUpdateRequest;
import com.vire.code.evaluate.entity.form.WeightAllocationSaveForm;
import com.vire.code.evaluate.entity.model.*;
import com.vire.code.evaluate.entity.vo.*;
import com.vire.code.evaluate.evaluatecalc.Formula;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.EvaluationFileDataMapper;
import com.vire.code.evaluate.mapper.IndicatorEvaluationRecordMapper;
import com.vire.code.evaluate.mapper.IndicatorSystemNodeMapper;
import com.vire.code.evaluate.service.*;
import com.vire.code.evaluate.service.impl.weightgenerate.WeightGenerator;
import com.vire.code.evaluate.utils.OperatorUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.RegexUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 指标体系节点 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IndicatorSystemNodeServiceImpl extends ServiceImpl<IndicatorSystemNodeMapper, IndicatorSystemNode> implements IIndicatorSystemNodeService {
    public static final Logger LOGGER = LoggerFactory.getLogger(IndicatorSystemNodeServiceImpl.class);
    @Autowired
    private IIndicatorInfoService indicatorInfoService;

    @Autowired
    private IDataItemInfoService itemInfoService;

    @Autowired
    private IOperatorInfoService operatorInfoService;

    @Autowired
    private IWeightAllocationService weightAllocationService;

    @Autowired
    private IIndicatorDataRelationService relationService;

    @Autowired
    private IIndicatorSystemService systemService;

    @Autowired
    private IDataItemInfoService dataItemInfoService;

    @Autowired
    private ConfigValue configValue;

    @Autowired
    private IndicatorEvaluationRecordMapper indicatorEvaluationRecordMapper;

    /**
     * excel导入指标体系，标题行数
     */
    public static final int TITLE_ROWS = 2;


    @Override
    public List<IndicatorSystemNodeVo> nodeVosBySystemId(Integer id, List<Integer> levels) {
        //查询出所有节点
        List<IndicatorSystemNode> list = getIndicatorSystemNodes(id);

        //查询所有权重信息
        List<WeightAllocationVo> weightAllocationVos = getWeightAllocationVoList(list);

        //查询所有对应的指标体系
        List<IndicatorInfo> indicatorInfos = getIndicatorInfos(list);
        List<IndicatorInfoVo> indicatorInfoVos = BeanUtil.copyToList(indicatorInfos, IndicatorInfoVo.class);

        //结合对应数据
        return list.stream()
                .map(node -> {
                    IndicatorSystemNodeVo nodeVo = new IndicatorSystemNodeVo();
                    BeanUtil.copyProperties(node, nodeVo);
                    //匹配权重信息
                    for (WeightAllocationVo vo : weightAllocationVos) {
                        if (vo.getId().equals(node.getWeightAllocationId())) {
                            nodeVo.setWeightAllocationVo(vo);
                            break;
                        }
                    }
                    //匹配指标信息
                    for (IndicatorInfoVo vo : indicatorInfoVos) {
                        if (vo.getId().equals(node.getIndicatorId())) {
                            nodeVo.setIndicatorInfoVo(vo);
                            break;
                        }
                    }
                    return nodeVo;
                })
                //指标等级过滤
                .filter(node -> levels.contains(node.getIndicatorInfoVo().getLevel()))
                .collect(Collectors.toList());
    }

    @Override
    public List<IndicatorSystemNodeFullDto> nodeDtosBySystemId(Integer id) {
        //查询出所有节点
        List<IndicatorSystemNode> nodeList = getIndicatorSystemNodes(id);
        //查询所有权重信息
        List<WeightAllocationVo> weightAllocationVos = getWeightAllocationVoList(nodeList);

        //查询所有对应的指标体系
        List<IndicatorInfo> indicatorInfos = getIndicatorInfos(nodeList);

        //查询指标对应所有算子
        List<Integer> indicatorOperatorIds = indicatorInfos.stream().map(IndicatorInfo::getIndicatorOperatorId).collect(Collectors.toList());
        //查询节点对应的基础算子
        List<Integer> operatorIds = nodeList.stream().map(IndicatorSystemNode::getOperatorId).collect(Collectors.toList());

        List<Integer> allOperatorIds = new ArrayList<>(indicatorOperatorIds.size() + operatorIds.size());
        allOperatorIds.addAll(indicatorOperatorIds);
        allOperatorIds.addAll(operatorIds);

        List<OperatorInfo> operatorInfos = operatorIds.isEmpty() ? new ArrayList<>() : operatorInfoService.listByIds(allOperatorIds);
        Map<Integer, OperatorInfoDto> operatorInfoDtoMap = BeanUtil.copyToList(operatorInfos, OperatorInfoDto.class)
                .stream()
                .collect(Collectors.toMap(OperatorInfoDto::getId, e -> e));


        //指标匹配算子
        List<IndicatorInfoDto> indicatorInfoDtos = indicatorInfos.stream().map(e -> {
            IndicatorInfoDto indicatorInfoDto = BeanUtil.copyProperties(e, IndicatorInfoDto.class);
            //指标算子
            OperatorInfoDto custom = operatorInfoDtoMap.get(e.getIndicatorOperatorId());
            indicatorInfoDto.setIndicatorOperatorDto(custom);
            return indicatorInfoDto;
        }).collect(Collectors.toList());


        //结合对应数据
        return nodeList.stream()
                .map(node -> {
                    IndicatorSystemNodeFullDto nodeFullDto = BeanUtil.copyProperties(node, IndicatorSystemNodeFullDto.class);
                    SystemNodePropertiesDto propertiesDto = JSONUtil.toBean(node.getProperties(), SystemNodePropertiesDto.class);
                    nodeFullDto.setPropertiesDto(propertiesDto);
                    //匹配权重信息
                    for (WeightAllocationVo vo : weightAllocationVos) {
                        if (vo.getId().equals(node.getWeightAllocationId())) {
                            nodeFullDto.setWeightAllocationVo(vo);
                            break;
                        }
                    }
                    //匹配指标信息
                    for (IndicatorInfoDto dto : indicatorInfoDtos) {
                        if (dto.getId().equals(node.getIndicatorId())) {
                            nodeFullDto.setIndicatorInfoDto(dto);
                            break;
                        }
                    }
                    //匹配基础算子
                    OperatorInfoDto basic = operatorInfoDtoMap.get(node.getOperatorId());
                    nodeFullDto.setOperatorInfoDto(basic);
                    return nodeFullDto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 生成权重VO列表
     */
    private List<WeightAllocationVo> getWeightAllocationVoList(List<IndicatorSystemNode> nodeList) {
        List<WeightAllocation> weightAllocations = getWeightAllocations(nodeList);

        return weightAllocations.stream().map(w -> {
            WeightAllocationVo vo = new WeightAllocationVo();
            BeanUtil.copyProperties(w, vo);
            List<WeightItemVo> itemVos = JSON.parseArray(w.getData(), WeightItemVo.class);
            for (WeightItemVo itemVo : itemVos) {
                for (IndicatorSystemNode node : nodeList) {
                    if (itemVo.getNodeId().equals(node.getId())) {
                        itemVo.setName(node.getName());
                        break;
                    }
                }
            }
            vo.setDataVo(itemVos);
            return vo;
        }).collect(Collectors.toList());
    }

    private List<IndicatorInfo> getIndicatorInfos(List<IndicatorSystemNode> list) {
        List<Integer> indicatorIds = list.stream()
                .map(IndicatorSystemNode::getIndicatorId)
                .distinct()
                .collect(Collectors.toList());
        List<IndicatorInfo> indicatorInfos = new ArrayList<>();
        if (!indicatorIds.isEmpty()) {
            indicatorInfos = indicatorInfoService.listByIds(indicatorIds);
        }
        return indicatorInfos;
    }

    private List<WeightAllocation> getWeightAllocations(List<IndicatorSystemNode> list) {
        List<Integer> weightIds = list.stream()
                .map(IndicatorSystemNode::getWeightAllocationId)
                .collect(Collectors.toList());
        List<WeightAllocation> weightAllocations = new ArrayList<>();
        if (!weightIds.isEmpty()) {
            weightAllocations = weightAllocationService.listByIds(weightIds);
        }
        return weightAllocations;
    }

    @Override
    public List<IndicatorSystemNode> getIndicatorSystemNodes(Integer systemId) {
        LambdaQueryWrapper<IndicatorSystemNode> queryWrapper = new QueryWrapper<IndicatorSystemNode>()
                .lambda()
                .eq(IndicatorSystemNode::getIndicatorSystemId, systemId);
        return list(queryWrapper);
    }

    @Override
    public List<IndicatorSystemNode> nodesBySystemId(Integer id) {
        //查询出所有
        return getIndicatorSystemNodes(id);
    }

    @Override
    public boolean removeNodesByNodeId(Integer id) {
        //获取节点信息
        IndicatorSystemNode node = getById(id);
        if (node == null) {
            return true;
        }

        List<Integer> ids = new ArrayList<>();
        ids.add(id);
        while (!ids.isEmpty()) {
            //查询所有子节点id
            List<IndicatorSystemNode> subNodes = getChildrenNodesByParentsId(ids);
            List<Integer> subIds = subNodes.stream().map(IndicatorSystemNode::getId).collect(Collectors.toList());
            List<Integer> weightIds = subNodes.stream().map(IndicatorSystemNode::getWeightAllocationId).collect(Collectors.toList());

            checkNodeDelete(id);
            //删除节点
            boolean ok = removeByIds(ids);
            if (!ok) {
                //抛出异常回滚
                throw new EeServiceException("删除失败");
            }
            //删除子节点所有权重信息
            weightAllocationService.removeByIds(weightIds);

            //替换层级
            ids = subIds;
        }

        //删除当前节点权重
        weightAllocationService.removeById(node.getWeightAllocationId());

        //更新父节点权重信息
        updateWeightByParentNodeId(node.getParentId());

        return true;
    }

    private void checkNodeDelete(Integer ids) {
        //检查节点是否被结果引用
        Integer count = indicatorEvaluationRecordMapper.selectCount(Wrappers.<IndicatorEvaluationRecord>lambdaQuery()
                .in(IndicatorEvaluationRecord::getIndicatorNodeId, ids));
        if (count > 0) {
            throw new ServiceException("节点存在计算结果，不能删除");
        }
    }

    @Override
    public void removeNodesBySystemId(Integer systemId) {
        List<Integer> weightIds = lambdaQuery()
                .eq(IndicatorSystemNode::getIndicatorSystemId, systemId)
                .select(IndicatorSystemNode::getWeightAllocationId)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .map(IndicatorSystemNode::getWeightAllocationId)
                .collect(Collectors.toList());
        //删除权重
        if (weightIds.size() > 0) {
            weightAllocationService.removeByIds(weightIds);
        }
        //删除节点
        lambdaUpdate()
                .eq(IndicatorSystemNode::getIndicatorSystemId, systemId)
                .remove();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public IndicatorSystemNode saveTreeNode(IndicatorSystemNodeSaveForm form) {
        IndicatorInfo indicatorInfo = indicatorInfoService.getById(form.getIndicatorId());
        //根节点可以为空
        if (form.getParentId() == null) {
            //验证是否为一级指标，且没有其他根节点
            boolean isLevel1 = indicatorInfo.getLevel() == IndicatorLevel.LEVEL1;
            IndicatorSystemNode rootNode = getRootNode(form.getIndicatorSystemId());
            if (!isLevel1) {
                throw new EeServiceException("根节点必须是一级指标");
            }
            if (rootNode != null && !Objects.equals(rootNode.getId(), form.getId())) {
                throw new EeServiceException("已经存在根节点");
            }
        } else {
            IndicatorSystemNode parentNode = getById(form.getParentId());
            if (parentNode == null) {
                throw new EeServiceException("父节点不存在");
            }
            IndicatorInfo parentIndicator = indicatorInfoService.getById(parentNode.getIndicatorId());
            //验证指标的层级关系，可跳级，2级 可重复挂节点
            if (parentIndicator.getLevel() >= indicatorInfo.getLevel()
                    && (parentIndicator.getLevel() != 2 || !parentIndicator.getLevel().equals(indicatorInfo.getLevel()))) {
                throw new EeServiceException("节点层级错误");
            }
        }

        //设置节点默认值
        IndicatorSystemNode node = new IndicatorSystemNode();
        node.setName(indicatorInfo.getName());
        node.setIndicatorId(form.getIndicatorId());
        node.setIndicatorSystemId(form.getIndicatorSystemId());

        //默认算子关联
        Integer indicatorDefaultOperatorId = configValue.getIndicatorDefaultOperatorId();
        OperatorInfo operatorInfo = operatorInfoService.getById(indicatorDefaultOperatorId);
        if (ObjectUtil.isNull(operatorInfo)) {
            throw new ServiceException("默认算子数据为空,请修改默认算子后再次尝试");
        }
        node.setOperatorId(indicatorDefaultOperatorId);

        //设置节点关联关系
        node.setParentId(form.getParentId());

        Map defaultProperties = JSONUtil.toBean(IndicatorDefault.DEFAULT_PROPERTIES, Map.class);
        Map properties = JSONUtil.toBean(indicatorInfo.getDataProperties(), Map.class);

        defaultProperties.putAll(properties);
        String s = JSONUtil.toJsonStr(defaultProperties);
        node.setProperties(s);

        if (form.getId() != null) {
            node.setId(form.getId());
            //修改
            updateById(node);
        } else {
            //新增,添加节点到体系树中
            save(node);
        }

        if (form.getParentId() != null) {
            //重新分配权重信息
            updateWeightByParentNodeId(form.getParentId());
        }
        return node;
    }

    @Override
    public boolean setNodePropertiesByMap(Integer nodeId, SystemNodePropertiesDto dataProperties) {
        IndicatorSystemNode systemNode = getById(nodeId);
        IndicatorInfo indicatorInfo = indicatorInfoService.getById(systemNode.getIndicatorId());
        if (indicatorInfo.getLevel() != 3) {
            throw new EeServiceException("只有三级指标能编辑指标属性");
        }

        //数据属性，json配置信息：包含type,min,max,aimValue
        Map<String, Object> map = BeanUtil.beanToMap(dataProperties);
        //基础算子放单独一列
        map.remove("operatorId");
        String jsonStr = JSONUtil.toJsonStr(map);
        IndicatorSystemNode node = new IndicatorSystemNode();
        node.setId(nodeId);
        node.setOperatorId(dataProperties.getOperatorId());
        node.setProperties(jsonStr);
        return updateById(node);
    }

    @Override
    public void setNodePropertiesByMap(Map<Integer, SystemNodePropertiesDto> dataPropertiesMap) {
        List<IndicatorSystemNode> list = dataPropertiesMap.entrySet().stream().map(e -> {
            //数据属性，json配置信息：包含type,min,max,aimValue
            Map<String, Object> map = BeanUtil.beanToMap(e.getValue());
            //基础算子放单独一列
            map.remove("operatorId");
            String jsonStr = JSONUtil.toJsonStr(map);
            IndicatorSystemNode node = new IndicatorSystemNode();
            node.setId(e.getKey());
            node.setOperatorId(e.getValue().getOperatorId());
            node.setProperties(jsonStr);
            return node;
        }).collect(Collectors.toList());
        updateBatchById(list);

    }

    /**
     * 通过父节点id查询子节点
     *
     * @param ids 父节点id
     * @return 子节点
     */
    private List<IndicatorSystemNode> getChildrenNodesByParentsId(List<Integer> ids) {
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<IndicatorSystemNode> querySubNodesId = new QueryWrapper<IndicatorSystemNode>()
                .lambda()
                .in(IndicatorSystemNode::getParentId, ids);
        return list(querySubNodesId);
    }


    /**
     * 查询子节点id
     *
     * @param ids 父节点ids
     * @return 子节点
     */
    private List<Integer> getChildrenNodeIds(List<Integer> ids) {
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<IndicatorSystemNode> querySubNodesId = new QueryWrapper<IndicatorSystemNode>()
                .lambda()
                .select(IndicatorSystemNode::getId)
                .in(IndicatorSystemNode::getParentId, ids);
        return list(querySubNodesId).stream()
                .map(IndicatorSystemNode::getId)
                .collect(Collectors.toList());
    }

    /**
     * 通过父节点id更新权重信息
     */
    public void updateWeightByParentNodeId(Integer parentNodeId) {
        if (parentNodeId == null) {
            return;
        }
        //子节点
        List<Integer> childrenNodeIds = getChildrenNodeIds(Collections.singletonList(parentNodeId));
        //更新权重
        updateWeightByParentAndChildrenNodeId(parentNodeId, childrenNodeIds);
    }

    /**
     * 通过父节点id和子节点id更新权重信息
     */
    public void updateWeightByParentAndChildrenNodeId(Integer parentNodeId, List<Integer> childrenNodeIds) {
        //生成每一个权重平均分配
        List<BigDecimal> avg = WeightGenerator.useAvg(childrenNodeIds.size());
        //更新权重
        WeightAllocationSaveForm saveForm = new WeightAllocationSaveForm();
        saveForm.setIndicatorSystemNodeId(parentNodeId);
        saveForm.setType(WeightAllocationType.MANUEL);
        ArrayList<WeightItemDto> itemDtos = new ArrayList<>(childrenNodeIds.size());
        for (int i = 0; i < childrenNodeIds.size(); i++) {
            WeightItemDto weightItemDto = new WeightItemDto();
            weightItemDto.setNodeId(childrenNodeIds.get(i));
            weightItemDto.setWeight(avg.get(i));
            itemDtos.add(weightItemDto);
        }
        saveForm.setData(itemDtos);
        //更新权重
        weightAllocationService.setWeightByNodeId(saveForm);
    }


    /**
     * 获取根节点
     *
     * @param systemId 体系id
     */
    private IndicatorSystemNode getRootNode(Integer systemId) {
        LambdaQueryWrapper<IndicatorSystemNode> wrapper = new LambdaQueryWrapper<IndicatorSystemNode>()
                .eq(IndicatorSystemNode::getIndicatorSystemId, systemId)
                .isNull(IndicatorSystemNode::getParentId);
        List<IndicatorSystemNode> list = list(wrapper);
        if (list.size() == 0) {
            return null;
        }
        return list.get(0);
    }


    /**
     * 获取节点是几级指标
     *
     * @return 指标层级
     */
    @Override
    public int getNodeIndicatorLevel(Integer nodeId) {
        IndicatorSystemNode systemNode = getById(nodeId);
        IndicatorInfo indicatorInfo = indicatorInfoService.getById(systemNode.getIndicatorId());
        return indicatorInfo.getLevel();
    }

    @Override
    public Map<Integer, Integer> getNodeIndicatorLevelMap(List<Integer> nodeIds) {
        if (nodeIds.size() == 0) {
            return new HashMap<>();
        }
        List<IndicatorSystemNode> nodes = listByIds(nodeIds);
        List<Integer> indicatorIds = nodes.stream()
                .map(IndicatorSystemNode::getIndicatorId).collect(Collectors.toList());
        List<IndicatorInfo> indicatorInfos = indicatorInfoService.listByIds(indicatorIds);
        //nodeId-indicatorId
        Map<Integer, Integer> nodeIndicator = nodes.stream()
                .collect(Collectors.toMap(IndicatorSystemNode::getId, IndicatorSystemNode::getIndicatorId));
        //indicatorId-level
        Map<Integer, Integer> idLevel = indicatorInfos.stream()
                .collect(Collectors.toMap(IndicatorInfo::getId, IndicatorInfo::getLevel));
        return nodeIds.stream().collect(Collectors.toMap(id -> id, id -> {
            Integer indicatorId = nodeIndicator.get(id);
            return idLevel.get(indicatorId) == null ? 0 : idLevel.get(indicatorId);
        }));
    }

    @Override
    public Map<Integer, OperatorInfoDto> getNodeIndicatorOperators(List<Integer> nodeIds) {
        if (nodeIds.isEmpty()) {
            return new HashMap<>();
        }
        List<IndicatorSystemNode> nodeList = listByIds(nodeIds);
        List<IndicatorInfo> indicatorInfoList = getIndicatorInfos(nodeList);
        //指标算子ids
        List<Integer> opIds = indicatorInfoList.stream()
                .map(IndicatorInfo::getIndicatorOperatorId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (opIds.isEmpty()) {
            return new HashMap<>();
        }
        //获取指标算子
        List<OperatorInfo> operatorInfos = operatorInfoService.listByIds(opIds);
        //opId-op
        Map<Integer, OperatorInfoDto> dtoMap = BeanUtil.copyToList(operatorInfos, OperatorInfoDto.class).stream()
                .collect(Collectors.toMap(OperatorInfoDto::getId, e -> e));
        //inId-opId
        Map<Integer, IndicatorInfo> map = indicatorInfoList.stream()
                .collect(Collectors.toMap(IndicatorInfo::getId, e -> e));
        //node
        return nodeList.stream()
                .collect(Collectors.toMap(IndicatorSystemNode::getId, node -> {
                    Integer indicatorId = node.getIndicatorId();
                    IndicatorInfo indicatorInfo = map.get(indicatorId);
                    OperatorInfoDto operatorInfoDto = dtoMap.get(indicatorInfo.getIndicatorOperatorId());
                    operatorInfoDto.setDataBinding(indicatorInfo.getDataBinding());
                    return operatorInfoDto;
                }));
    }

    @Override
    public OperatorInfoDto getNodeIndicatorOperator(Integer nodeId) {
        Map<Integer, OperatorInfoDto> map = getNodeIndicatorOperators(Collections.singletonList(nodeId));
        if (map.isEmpty()) {
            LOGGER.warn("根据节点id({})查找指标算子失败", nodeId);
            return null;
        }
        return (OperatorInfoDto) map.values().toArray()[0];
    }

    @Override
    public List<DataItemInfoVo> getOperatorDataItems(Integer nodeId) {
        OperatorInfoDto dto = getNodeIndicatorOperator(nodeId);
        if (dto == null) {
            return Collections.emptyList();
        }
        List<Integer> itemIds = OperatorUtil.getItemIds(dto);
        if (itemIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<DataItemInfo> itemInfos = itemInfoService.listByIds(itemIds);
        return BeanUtil.copyToList(itemInfos, DataItemInfoVo.class);
    }

    @Override
    public List<EvaluationDataInfo> getNodeRelatedDataInfos(Integer nodeId, Integer configId) {
        return relationService.getDataInfoByNodeIdAndConfigId(nodeId, configId);
    }

    @Override
    public List<EvaluationFileData> getNodeRelatedFileDataInfos(Integer datasetId) {
        EvaluationFileDataMapper fileDataMapper = ApplicationContext.getBean(EvaluationFileDataMapper.class);
        return fileDataMapper.selectList(Wrappers.<EvaluationFileData>lambdaQuery()
                .select(EvaluationFileData::getId, EvaluationFileData::getDataSetId, EvaluationFileData::getItemName)
                .eq(EvaluationFileData::getDataSetId, datasetId));
    }

    @Override
    public void parseExcel(Integer systemId, MultipartFile file) throws Exception {
        //验证指标体系是否存在
        IndicatorSystem system = systemService.getById(systemId);
        if (system == null) {
            throw new EeServiceException("指标体系不存在");
        }

        List<SystemNodeImport> importList = ExcelUtil.importExcelToObject(file.getInputStream(), 0, TITLE_ROWS, SystemNodeImport.class);
        if (importList.size() == 0) {
            throw new EeServiceException("没有需要导入的数据");
        }
        List<IndicatorSystemNode> nodeList = nodesBySystemId(systemId);
        //nodeName-nodeId
        Map<String, Integer> oldNameIdMap = nodeList.stream().collect(Collectors.toMap(IndicatorSystemNode::getName, IndicatorSystemNode::getId));

        //name-parentName
        Map<String, String> nameMap = generateNameMap(importList);

        //name-childrenNames
        Map<String, List<String>> childrenMap = nameMap.entrySet()
                .stream()
                .filter(e -> StringUtils.isNotEmpty(e.getValue()))
                .collect(Collectors.groupingBy(Map.Entry::getValue,
                        Collectors.mapping(Map.Entry::getKey, Collectors.toList())));

        String rootName = importList.get(0).getLevel1Name();
        //指标名称-指标信息, 查询所有指标库
        Map<String, IndicatorInfo> indicatorInfoMap = indicatorInfoService.list()
                .stream()
                .collect(Collectors.toMap(IndicatorInfo::getName, e -> e));
        //三级节点名称 - 对应导入
        Map<String, SystemNodeImport> level3ImportMap = importList.stream().collect(Collectors.toMap(SystemNodeImport::getNodeName, e -> e));
        //查询所有数据项
        Map<String, DataItemInfo> dataItemInfoMap = dataItemInfoService.list()
                .stream()
                .collect(Collectors.toMap(DataItemInfo::getName, e -> e));

        //从根节点开始
        List<IndicatorSystemNode> newNodes = new ArrayList<>();
        addNodeIndicatorRecursive(systemId, rootName, rootName, null,
                childrenMap, indicatorInfoMap, level3ImportMap, dataItemInfoMap, oldNameIdMap, newNodes);

        //删除剩余节点和权重
        removeNodeAndWeightByIds(new ArrayList<>(oldNameIdMap.values()));

        //设置节点属性
        Map<Integer, SystemNodePropertiesDto> paraMap = newNodes.stream()
                .filter(e -> level3ImportMap.get(e.getName()) != null)
                .collect(Collectors.toMap(IndicatorSystemNode::getId, e -> {
                    String name = e.getName();
                    SystemNodeImport nodeImport = level3ImportMap.get(name);
                    return toPropertiesPara(nodeImport);
                }));
        setNodePropertiesByMap(paraMap);
    }

    /**
     * SystemNodeImport转节点参数
     */
    public SystemNodePropertiesDto toPropertiesPara(SystemNodeImport nodeImport) {
        String dataTypeName = nodeImport.getDataTypeName();
        String englishName = DataTypeEnum.toEnglishName(dataTypeName);

        SystemNodePropertiesDto para = new SystemNodePropertiesDto();
        OperatorInfo operatorInfo = operatorInfoService.lambdaQuery()
                .eq(OperatorInfo::getName, nodeImport.getOperatorName())
                .select(OperatorInfo::getId)
                .one();
        if (operatorInfo != null) {
            para.setOperatorId(operatorInfo.getId());
        }
        para.setAimValue(nodeImport.getAimValue());
        para.setMax(nodeImport.getMax());
        para.setMin(nodeImport.getMin());
        para.setCorrelation(CorrelationEnum.nameOf(nodeImport.getCorrelation()).getCode());

        para.setType(englishName);
        return para;
    }

    //删除节点及关联的权重信息
    private void removeNodeAndWeightByIds(List<Integer> nodeIds) {
        if (nodeIds.size() == 0) {
            return;
        }
        List<Integer> weightIds = lambdaQuery()
                .in(IndicatorSystemNode::getId, nodeIds)
                .select(IndicatorSystemNode::getWeightAllocationId)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .map(IndicatorSystemNode::getWeightAllocationId)
                .collect(Collectors.toList());
        //删除权重
        if (weightIds.size() > 0) {
            weightAllocationService.removeByIds(weightIds);
        }
        //删除节点
        removeByIds(nodeIds);
    }

    /**
     * 递归创建
     */
    private IndicatorSystemNode addNodeIndicatorRecursive(Integer systemId,
                                                          String rootName,
                                                          String fullName,
                                                          Integer parentNodeId,
                                                          Map<String, List<String>> childrenMap,
                                                          Map<String, IndicatorInfo> indicatorInfoMap,
                                                          Map<String, SystemNodeImport> level3ImportMap,
                                                          Map<String, DataItemInfo> dataItemInfoMap,
                                                          Map<String, Integer> oldNameIdMap,
                                                          List<IndicatorSystemNode> newNodes) {

        String nameWeightRegular = configValue.getExcelImportNodeNameWeightRegular();
        String nodeName = fullName.replaceFirst(nameWeightRegular, "");

        int level = IndicatorLevel.LEVEL2;
        SystemNodeImport level3Import = level3ImportMap.get(nodeName);
        if (level3Import != null) {
            level = IndicatorLevel.LEVEL3;
        }
        if (Objects.equals(fullName, rootName)) {
            level = IndicatorLevel.LEVEL1;
        }

        //新增节点
        IndicatorSystemNodeSaveForm addForm = new IndicatorSystemNodeSaveForm();
        addForm.setIndicatorSystemId(systemId);
        IndicatorInfo indicatorInfo = indicatorInfoMap.get(nodeName);
        if (indicatorInfo == null) {
            //需要新增指标,新增并获取指标
            indicatorInfo = addGetIndicatorInfo(dataItemInfoMap, nodeName, level, level3Import);
            //增加到map中
            indicatorInfoMap.put(indicatorInfo.getName(), indicatorInfo);
        } else {
            //TODO 指标存在，是否需要更新对应算子？？？界面不能更改，暂时不更新
        }
        addForm.setIndicatorId(indicatorInfo.getId());
        addForm.setParentId(parentNodeId);

        Integer id = oldNameIdMap.get(nodeName);
        if (id != null) {
            //存在同名节点，更新该节点
            addForm.setId(id);
            //移除节点，不用删除
            oldNameIdMap.remove(nodeName);
        }
        IndicatorSystemNode node = saveTreeNode(addForm);
        newNodes.add(node);

        List<String> childrenNames = childrenMap.get(fullName);

        if (childrenNames != null) {
            List<IndicatorSystemNode> children = new ArrayList<>();
            //处理子节点
            for (String childName : childrenNames) {
                IndicatorSystemNode childNode = addNodeIndicatorRecursive(systemId, rootName, childName, node.getId(), childrenMap,
                        indicatorInfoMap, level3ImportMap, dataItemInfoMap, oldNameIdMap, newNodes);
                children.add(childNode);
            }
            //获取excel中的权重信息，更新权重
            List<WeightItemDto> weightData = getWeightItemDtoList(childrenNames, children);

            WeightAllocationSaveForm saveForm = new WeightAllocationSaveForm();
            saveForm.setType(WeightAllocationType.MANUEL);
            saveForm.setIndicatorSystemNodeId(node.getId());
            saveForm.setData(weightData);
            weightAllocationService.setWeightByNodeId(saveForm);
        }

        return node;
    }

    private IndicatorInfo addGetIndicatorInfo(Map<String, DataItemInfo> dataItemInfoMap, String nodeName, int level, SystemNodeImport level3Import) {
        IndicatorInfo indicatorInfo;
        IndicatorInfoAddForm indicatorInfoAddForm = new IndicatorInfoAddForm();
        indicatorInfoAddForm.setName(nodeName);
        indicatorInfoAddForm.setLevel(level);
        indicatorInfoAddForm.setDataProperties(IndicatorDefault.DEFAULT_PROPERTIES);
        indicatorInfoAddForm.setDescription("");
        if (level == IndicatorLevel.LEVEL3) {
            //三级指标
            indicatorInfoAddForm.setIndicatorType(IndicatorInfoType.indicatorTypeValueOfName(level3Import.getIndicatorTypeName()));
            indicatorInfoAddForm.setFormula(level3Import.getFormula());
            List<String> variableList = Formula.getVariableList(level3Import.getFormula());
            List<Map<String, Object>> variables = variableList.stream().map(v -> {
                HashMap<String, Object> map = new HashMap<>();
                map.put("name", v);
                DataItemInfo dataItemInfo = dataItemInfoMap.get(v);
                if (dataItemInfo == null) {
                    throw new EeServiceException("公式中(" + v + ")数据项不存在");
                }
                map.put("dataItemId", dataItemInfo.getId());
                return map;
            }).collect(Collectors.toList());
            indicatorInfoAddForm.setDataVariables(variables);
        }
        //保存指标
        indicatorInfo = indicatorInfoService.addIndicator(indicatorInfoAddForm);
        return indicatorInfo;
    }

    /**
     * 生成权重信息
     *
     * @param children 子节点
     */
    private List<WeightItemDto> getWeightItemDtoList(List<String> fullNames, List<IndicatorSystemNode> children) {
        String nameWeightRegular = configValue.getExcelImportNodeNameWeightRegular();
        ArrayList<WeightItemDto> noWeightList = new ArrayList<>();
        final BigDecimal[] sum = {new BigDecimal("0.00")};
        sum[0] = sum[0].setScale(2, RoundingMode.HALF_UP);
        //从名称中获取权重
        List<WeightItemDto> weightData = new ArrayList<>();
        for (int i = 0; i < fullNames.size(); i++) {
            WeightItemDto weightItemDto = new WeightItemDto();
            weightItemDto.setNodeId(children.get(i).getId());
            String weightStr = RegexUtils.get(nameWeightRegular, fullNames.get(i), 1);
            BigDecimal weight = null;
            if (StringUtils.isNotEmpty(weightStr)) {
                weight = new BigDecimal(weightStr);
                sum[0] = sum[0].add(weight);
            } else {
                noWeightList.add(weightItemDto);
            }
            weightItemDto.setWeight(weight);
            weightData.add(weightItemDto);
        }

        //没有指定权重，平均分配
        if (noWeightList.size() != 0) {
            List<BigDecimal> avg = WeightGenerator.useAvg(noWeightList.size(), BigDecimal.ONE.subtract(sum[0]));
            for (int i = 0; i < noWeightList.size(); i++) {
                noWeightList.get(i).setWeight(avg.get(i));
            }
        }
        return weightData;
    }


    /**
     * 名称-父节点名称
     */
    private static Map<String, String> generateNameMap(List<SystemNodeImport> importList) {
        Map<String, String> nameMap = new HashMap<>();
        if (importList.size() == 0) {
            return new HashMap<>();
        }
        String level1Name = importList.get(0).getLevel1Name();
        nameMap.put(level1Name, null);
        for (SystemNodeImport nodeImport : importList) {
            String level2Name = nodeImport.getLevel2Name();
            String level3Name = nodeImport.getLevel3Name();
            String level4Name = nodeImport.getLevel4Name();
            String level5Name = nodeImport.getLevel5Name();
            nameMap.put(level2Name, level1Name);
            nameMap.put(level3Name, level2Name);
            nameMap.put(level4Name, level3Name);
            nameMap.put(level5Name, level4Name);
            if (StringUtils.isNotEmpty(level5Name)) {
                nameMap.put(nodeImport.getNodeName(), level5Name);
            } else if (StringUtils.isNotEmpty(level4Name)) {
                nameMap.put(nodeImport.getNodeName(), level4Name);
            } else if (StringUtils.isNotEmpty(level3Name)) {
                nameMap.put(nodeImport.getNodeName(), level3Name);
            } else if (StringUtils.isNotEmpty(level2Name)) {
                nameMap.put(nodeImport.getNodeName(), level2Name);
            } else if (StringUtils.isNotEmpty(level1Name)) {
                nameMap.put(nodeImport.getNodeName(), level1Name);
            } else {
                throw new EeServiceException("表结构异常");
            }
        }
        nameMap.remove("");
        nameMap.remove(null);
        return nameMap;
    }


    @Override
    public List<IndicatorInfo> getIndicatorInfoByNodeIds(List<Integer> nodeIds) {
        if (nodeIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<IndicatorSystemNode> nodeList = listByIds(nodeIds);
        return getIndicatorInfos(nodeList);
    }

    @Override
    public List<IndicatorSystemNode> getNodesByIndicatorId(Integer indicatorId) {
        return lambdaQuery().eq(IndicatorSystemNode::getIndicatorId, indicatorId)
                .list();
    }

    @Override
    public String etDataItemNameById(Integer operatorId) {

        try {
            OperatorInfo byId = operatorInfoService.getById(operatorId);
            return byId.getName();
        } catch (Exception e) {
            return "";
        }

    }

    @Override
    public List<DataItemInfoVo> getSystemDataItems(Integer systemId) {
        LambdaQueryWrapper<IndicatorSystemNode> query = new QueryWrapper<IndicatorSystemNode>()
                .lambda()
                .eq(IndicatorSystemNode::getIndicatorSystemId, systemId);
        List<IndicatorSystemNode> systemNodes = list(query);

        List<DataItemInfoVo> dataItems = new ArrayList<>();
        for (IndicatorSystemNode systemNode : systemNodes) {
            List<DataItemInfoVo> items = getOperatorDataItems(systemNode.getId());
            dataItems.addAll(items);
        }

        return dataItems;
    }

    @Override
    public void updateAimValue(IndicatorSystemNodeUpdateRequest request) {
        IndicatorSystemNode indicatorSystemNode = validateExist(request.getId());

        String properties = indicatorSystemNode.getProperties();

        JSONObject jsonObject = JSONObject.parse(properties);
        jsonObject.put("aimValue",request.getAimValue());
        properties = JSONObject.toJSONString(jsonObject);

        indicatorSystemNode.setProperties(properties);
        updateById(indicatorSystemNode);
    }

    private IndicatorSystemNode validateExist(Long id) {
        IndicatorSystemNode indicatorSystemNode = getById(id);
        if (ObjectUtil.isNull(indicatorSystemNode)) {
            throw new ServiceException("节点不存在");
        }
        return indicatorSystemNode;
    }

}
