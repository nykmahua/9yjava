package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibrarySaveRequest;
import com.vire.code.behavior.entity.model.v2.NodeLibrary;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryInfoVO;
import com.vire.code.behavior.mapper.v2.NodeLibraryMapper;
import com.vire.code.behavior.service.v2.INodeLibraryService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 节点库服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Service
public class NodeLibraryServiceImpl extends ServiceImpl<NodeLibraryMapper, NodeLibrary> implements INodeLibraryService {

    @Override
    public NodeLibraryInfoVO getInfo(Long id) {
        NodeLibrary nodeLibrary = validateExist(id);
        return BeanUtil.toBean(nodeLibrary,NodeLibraryInfoVO.class);
    }

    @Override
    public Long create(NodeLibrarySaveRequest request) {
        validateNameExist(request.getNodeName(),null,request.getGroupId());
        NodeLibrary nodeLibrary = BeanUtil.toBean(request,NodeLibrary.class);
        save(nodeLibrary);
        return nodeLibrary.getId();
    }

    @Override
    public void update(NodeLibraryEditRequest request) {
        validateNameExist(request.getNodeName(),request.getId(),request.getGroupId());
        validateExist(request.getId());
        NodeLibrary nodeLibrary = BeanUtil.toBean(request,NodeLibrary.class);
        updateById(nodeLibrary);
    }


    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public Map<Long, List<NodeLibrary>> selectMapByNodeTypeAndKeyword(String nodeType, String keyword) {
        List<NodeLibrary> nodeLibraryList = selectListByNodeTypeAndKeyword(nodeType, keyword);
        return CollUtils.groupBy(nodeLibraryList,NodeLibrary::getGroupId);
    }

    private List<NodeLibrary> selectListByNodeTypeAndKeyword(String nodeType,String keyword) {
        LambdaQueryWrapper<NodeLibrary> queryWrapper = Wrappers.lambdaQuery(NodeLibrary.class)
                .eq(NodeLibrary::getNodeType, nodeType)
                .like(StrUtils.isNotBlank(keyword), NodeLibrary::getNodeName, keyword);
        return list(queryWrapper);
    }


    private void validateNameExist(String name,Long id,Long groupId) {
        LambdaQueryWrapper<NodeLibrary> queryWrapper = Wrappers.lambdaQuery(NodeLibrary.class)
                .eq(NodeLibrary::getNodeName,name)
                .ne(ObjectUtil.isNotNull(id),NodeLibrary::getId,id)
                .eq(NodeLibrary::getGroupId,groupId);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("节点库名称已存在");
        }
    }

    private NodeLibrary validateExist(Long id) {
        NodeLibrary nodeLibrary = getById(id);
        if (ObjectUtil.isNull(nodeLibrary)) {
            throw new ServiceException("节点库不存在");
        }
        return nodeLibrary;
    }
}
