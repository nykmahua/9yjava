package com.vire.code.user.cache;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.user.entity.response.PermissionNodeResp;
import com.vire.code.user.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author liaojc
 * @date 2024/8/27 8:25
 */
@Component
public class PermissionCache {
    /**
     * 权限树
     */
    private List<PermissionNodeResp> rootTree = null;

    /**
     * 叶子节点权限列表
     */
    private List<PermissionNodeResp> leafPermissionList = null;

    private static final Object INIT_PERMISSION_LOCK = new Object();

    private static final Long ROOT_PARENT_ID = 0L;

    private static final Integer TMP_TYPE = 1;
    private static final Integer LEAF_TYPE = 2;

    @Autowired
    private PermissionService permissionService;

    public static class TmpCache {
        private List<PermissionNodeResp> rootTree = null;
        /**
         * 叶子节点权限列表
         */
        private List<PermissionNodeResp> leafPermissionList = null;

        public TmpCache(List<PermissionNodeResp> rootTree, List<PermissionNodeResp> leafPermissionList) {
            this.rootTree = rootTree;
            this.leafPermissionList = leafPermissionList;
        }

        public List<PermissionNodeResp> getRootTree() {
            return rootTree;
        }

        public void setRootTree(List<PermissionNodeResp> rootTree) {
            this.rootTree = rootTree;
        }

        public List<PermissionNodeResp> getLeafPermissionList() {
            return leafPermissionList;
        }

        public void setLeafPermissionList(List<PermissionNodeResp> leafPermissionList) {
            this.leafPermissionList = leafPermissionList;
        }
    }

    /**
     * 获取权限树
     *
     * @return
     */
    public TmpCache getRootTree() {
        synchronized (INIT_PERMISSION_LOCK) {
            if (rootTree == null) {
                // 进行权限树初始化
                initPermissionTree();
            }
            return new TmpCache(rootTree, leafPermissionList);
        }
    }

    /**
     * 失效缓存
     */
    public void expireCache() {
        synchronized (INIT_PERMISSION_LOCK) {
            rootTree = null;
            leafPermissionList = null;
        }
    }

    /**
     * 初始化权限树
     */
    private void initPermissionTree() {
        List<PermissionNodeResp> permissionNodeRespList = permissionService.allPermissionList();
        rootTree = constructPermissionTree(permissionNodeRespList);

        // 增加节点权限列表
        leafPermissionList = permissionNodeRespList.stream().filter(permissionNodeResp -> {
            Integer type = permissionNodeResp.getType();
            return LEAF_TYPE.equals(type);
        }).collect(Collectors.toList());
    }

    /**
     * 获取指定节点权限的权限树
     *
     * @param leafPermissionIds
     * @return
     */
    public List<PermissionNodeResp> getCertainPermissionTree(List<Long> leafPermissionIds) {
        if (CollectionUtil.isEmpty(leafPermissionIds)) {
            return Collections.emptyList();
        }
        TmpCache tmp = getRootTree();
        List<PermissionNodeResp> rootTree = tmp.getRootTree();
        List<PermissionNodeResp> leafPermissionList = tmp.getLeafPermissionList();
        Set<Long> parentIds = leafPermissionList.stream()
                .filter(node -> {
                    return leafPermissionIds.contains(node.getId());
                }).flatMap(PermissionCache::analyse).collect(Collectors.toSet());
        parentIds.addAll(leafPermissionIds);
        // 从根树中筛选合适的节点
        return filteredPermissionTree(rootTree, parentIds);
    }

    public boolean containAllPermissionCache(List<Long> leafPermissionIds, List<String> permissionCodes) {
        TmpCache tmp = getRootTree();
        List<PermissionNodeResp> leafPermissionList = tmp.getLeafPermissionList();
        Set<String> allPermissionCode = leafPermissionList.stream()
                .filter(node -> {
                    return leafPermissionIds.contains(node.getId());
                }).map(PermissionNodeResp::getCode).collect(Collectors.toSet());
        Optional<String> candidateCode = permissionCodes.stream().filter(code -> !allPermissionCode.contains(code))
                .findAny();
        if (candidateCode.isPresent()) {
            return false;
        }
        return true;
    }

    private List<PermissionNodeResp> filteredPermissionTree(List<PermissionNodeResp> tmpNodeList,
                                                            Set<Long> permissionIds) {
        List<PermissionNodeResp> tmpNode = new ArrayList<>();
        if (CollectionUtils.isEmpty(tmpNodeList)) {
            // 根节点
            return null;
        }
        for (PermissionNodeResp node : tmpNodeList) {
            if (permissionIds.contains(node.getId())) {
                PermissionNodeResp copy = BeanUtil.copyProperties(node, PermissionNodeResp.class);
                tmpNode.add(copy);

                List<PermissionNodeResp> children = node.getChildren();
                List<PermissionNodeResp> filteredNodes = filteredPermissionTree(children, permissionIds);
                copy.setChildren(filteredNodes);
            }
        }

        return tmpNode;
    }

    /**
     * 构建权限树节点
     *
     * @param sortedSourceList
     */
    private List<PermissionNodeResp> constructPermissionTree(List<PermissionNodeResp> sortedSourceList) {
        Map<Long, List<PermissionNodeResp>> permissionMap = sortedSourceList.stream()
                .collect(Collectors.groupingBy(PermissionNodeResp::getParentId));
        PermissionNodeResp rootNode = new PermissionNodeResp();
        rootNode.setId(ROOT_PARENT_ID);
        constructPermissionTreeInner(permissionMap, rootNode);
        return rootNode.getChildren();
    }

    private void constructPermissionTreeInner(Map<Long, List<PermissionNodeResp>> map, PermissionNodeResp node) {
        Long id = node.getId();
        List<PermissionNodeResp> children = map.get(id);
        if (CollectionUtils.isEmpty(children)) {
            // 代表当前节点为根节点
            node.setChildren(Collections.emptyList());
            return;
        }
        node.setChildren(children);
        for (PermissionNodeResp child : children) {
            // 构建子权限节点
            constructPermissionTreeInner(map, child);
        }
    }

    /**
     * 解析叶子节点的所有父类
     * node.parentPath
     * parentPath的值为xxx-xxx-xxx形式, 代表指定节点的所有父类ID, 以-分割
     *
     * @param node
     * @return
     */
    public static Stream<Long> analyse(PermissionNodeResp node) {
        String parentPath = node.getParentPath();
        // parentPath
        String[] token = parentPath.split("-");
        return Arrays.stream(token).map(Long::parseLong);
    }

}
