package com.vire.code.evaluate.utils;

import com.vire.code.evaluate.entity.vo.TreeNode;
import com.vire.code.evaluate.evaluatecalc.CalcTreeNode;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 树结构工具
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 10:27
 */
public class TreeNodeUtil {
    public static final Logger LOGGER = LoggerFactory.getLogger(TreeNodeUtil.class);

    /**
     * 转换位为结构
     *
     * @param treeNodeList 节点列表
     * @return 根节点
     */
    public static CalcTreeNode toTree(List<CalcTreeNode> treeNodeList) {
        Map<Integer, CalcTreeNode> treeNodeMap = treeNodeList.stream()
                .collect(Collectors.toMap(CalcTreeNode::getNodeId, node -> node));
        //将数据拼接为树结构
        CalcTreeNode root = null;
        for (CalcTreeNode treeNode : treeNodeList) {
            Integer parentNodeId = treeNode.getParentNodeId();
            if (parentNodeId == null) {
                root = treeNode;
            } else {
                CalcTreeNode parent = treeNodeMap.get(parentNodeId);
                if (parent != null) {
                    parent.addChild(treeNode);
                } else {
                    throw new EeServiceException("找不到父节点");
                }
            }
        }
        if (root == null) {
            LOGGER.error("找不到根节点：{}", treeNodeList);
            throw new EeServiceException("找不到根节点");
        }
        return root;
    }

    /**
     * 树结构转换
     */
    public static <T> List<TreeNode<T>> toTree(List<T> list, Function<? super T, Integer> idMapper, Function<? super T, Integer> parentIdMapper) {
        Map<Integer, TreeNode<T>> nodeMap = list.stream().collect(Collectors.toMap(idMapper, e -> {
            TreeNode<T> treeNode = new TreeNode<>();
            Integer id = idMapper.apply(e);
            Integer parentId = parentIdMapper.apply(e);
            treeNode.setId(id);
            treeNode.setParentId(parentId);
            treeNode.setNodeValue(e);
            return treeNode;
        }));

        List<TreeNode<T>> roots = new ArrayList<>();
        for (TreeNode<T> node : nodeMap.values()) {
            Integer parentId = node.getParentId();
            if (parentId == null) {
                roots.add(node);
                continue;
            }
            TreeNode<T> parent = nodeMap.get(parentId);
            if (parent != null) {
                parent.add(node);
            } else {
                //找不到父节点，放到根目录
                roots.add(node);
            }
        }
        return roots;
    }


}
