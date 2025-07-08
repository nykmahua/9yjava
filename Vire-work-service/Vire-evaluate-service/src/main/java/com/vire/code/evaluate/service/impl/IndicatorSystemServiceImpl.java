package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.evaluate.entity.dto.WeightItemDto;
import com.vire.code.evaluate.entity.form.IndicatorSystemAddForm;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.model.IndicatorSystemDataSetConfig;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.model.WeightAllocation;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.IndicatorSystemMapper;
import com.vire.code.evaluate.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    private IWeightAllocationService weightAllocationService;

    @Override
    public boolean add(IndicatorSystemAddForm para) {
        //校验指标体系分类ID是否存在
        boolean exists = classificationService.existsById(para.getClassificationId());
        if (!exists) {
            throw new EeServiceException("指标体系分类不存在");
        }

        Integer count = lambdaQuery().eq(IndicatorSystem::getName, para.getName())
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
        return save(entity);
    }

    @Override
    public boolean deleteIndicatorSystemById(Integer id) {
        Integer count = configService.lambdaQuery().eq(IndicatorSystemDataSetConfig::getIndicatorSystemId, id).count();
        if (count > 0) {
            throw new EeServiceException("指标体系已关联数据，不能删除");
        }

        boolean ok = removeById(id);
        if (!ok) {
            throw new EeServiceException("删除失败");
        }
        //删除指标体系关联节点
        ok = nodeService.removeNodesByNodeId(id);
        if (!ok) {
            throw new EeServiceException("删除失败");
        }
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
}
