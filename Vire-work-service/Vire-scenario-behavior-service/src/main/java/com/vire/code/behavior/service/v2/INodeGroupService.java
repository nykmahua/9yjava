package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupEditRequest;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupSaveRequest;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupSearchRequest;
import com.vire.code.behavior.entity.model.v2.NodeGroup;
import com.vire.code.behavior.entity.vo.v2.node.group.NodeGroupVO;

import java.util.List;

/**
 * <p>
 * 节点分组表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
public interface INodeGroupService extends IService<NodeGroup> {

    List<NodeGroupVO> list(NodeGroupSearchRequest searchRequest);

    Long create(NodeGroupSaveRequest request);

    void update(NodeGroupEditRequest request);

    void delete(Long id);

    /**
     * 校验是否存在并返回
     * @param id ID
     * @return 节点分组
     */
    NodeGroup validateExist(Long id);
}
