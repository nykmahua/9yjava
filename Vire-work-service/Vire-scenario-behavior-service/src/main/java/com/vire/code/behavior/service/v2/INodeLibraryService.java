package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibrarySaveRequest;
import com.vire.code.behavior.entity.model.v2.NodeLibrary;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryInfoVO;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryVO;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 节点库服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
public interface INodeLibraryService extends IService<NodeLibrary> {

    NodeLibraryInfoVO getInfo(Long id);

    Long create(NodeLibrarySaveRequest request);

    void update(NodeLibraryEditRequest request);

    void delete(Long id);

    /**
     * 查询节点库数据
     * @param nodeType 节点类型
     * @param keyword 关键字
     * @return 节点库数据
     */
    Map<Long, List<NodeLibraryVO>> selectMapByNodeTypeAndKeyword(String nodeType, String keyword);

    /**
     * 导入节点
     * @param importRequest 导入请求
     */
    void importNode(NodeLibraryImportRequest importRequest) throws Exception;

    /**
     * 校验节点是否存在
     * @param nodeId 节点 ID
     * @return 节点
     */
    NodeLibrary validateExist(Long nodeId);
}
