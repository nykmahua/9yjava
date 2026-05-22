package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupDeleteRequest;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupEditRequest;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupSaveRequest;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupSearchRequest;
import com.vire.code.behavior.entity.model.v2.NodeGroup;
import com.vire.code.behavior.entity.model.v2.NodeLibrary;
import com.vire.code.behavior.entity.vo.v2.node.group.NodeGroupVO;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryVO;
import com.vire.code.behavior.mapper.v2.NodeGroupMapper;
import com.vire.code.behavior.service.v2.INodeGroupService;
import com.vire.code.behavior.service.v2.INodeLibraryService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 节点分组表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Service
public class NodeGroupServiceImpl extends ServiceImpl<NodeGroupMapper, NodeGroup> implements INodeGroupService {

    @Resource
    private INodeLibraryService nodeLibraryService;

    @Override
    public List<NodeGroupVO> list(NodeGroupSearchRequest searchRequest) {
        // 1.查询节点组
        List<NodeGroup> list = selectListByNodeGroupType(searchRequest.getNodeType());
        // 2.查询节点
        Map<Long,List<NodeLibraryVO>> nodeLibraryMap = nodeLibraryService.selectMapByNodeTypeAndKeyword(searchRequest.getNodeType(),searchRequest.getKeyword());
        return buildNodeGroupTree(list,nodeLibraryMap);
    }

    @Override
    public Long create(NodeGroupSaveRequest request) {
        validateNameExist(request.getName(),request.getNodeGroupType(),null);
        NodeGroup nodeGroup = BeanUtil.toBean(request,NodeGroup.class);
        nodeGroup.setUniqueId(UUID.randomUUID().toString());
        save(nodeGroup);
        return nodeGroup.getId();
    }

    @Override
    public void update(NodeGroupEditRequest request) {
        validateNameExist(request.getName(),request.getNodeGroupType(),request.getId());
        validateExist(request.getId());
        NodeGroup nodeGroup = BeanUtil.toBean(request,NodeGroup.class);
        updateById(nodeGroup);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
        // 删除节点库
        nodeLibraryService.deleteByGroupId(id);
    }

    private List<NodeGroupVO> buildNodeGroupTree(List<NodeGroup> list, Map<Long, List<NodeLibraryVO>> nodeLibraryMap) {
        List<NodeGroupVO> nodeGroupVOList = BeanUtil.copyToList(list, NodeGroupVO.class);
        for (NodeGroupVO nodeGroupVO : nodeGroupVOList) {
            if (!nodeLibraryMap.containsKey(nodeGroupVO.getId())) {
                continue;
            }
            List<NodeLibraryVO> nodeLibraryVOList = nodeLibraryMap.get(nodeGroupVO.getId());
            nodeGroupVO.setNodeLibraryVOList(nodeLibraryVOList);
        }
        return nodeGroupVOList;
    }

    private List<NodeGroup> selectListByNodeGroupType(String nodeType) {
        LambdaQueryWrapper<NodeGroup> queryWrapper = Wrappers.lambdaQuery(NodeGroup.class)
                .eq(NodeGroup::getNodeGroupType, nodeType);
        return list(queryWrapper);
    }

    private void validateNameExist(String name,String nodeGroupType,Long id) {
        LambdaQueryWrapper<NodeGroup> queryWrapper = Wrappers.lambdaQuery(NodeGroup.class)
                .eq(NodeGroup::getName,name)
                .eq(NodeGroup::getNodeGroupType,nodeGroupType)
                .ne(ObjectUtil.isNotNull(id),NodeGroup::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("节点分组表名称已存在");
        }
    }

    @Override
    public NodeGroup validateExist(Long id) {
        NodeGroup nodeGroup = getById(id);
        if (ObjectUtil.isNull(nodeGroup)) {
            throw new ServiceException("节点分组表不存在");
        }
        return nodeGroup;
    }
}
