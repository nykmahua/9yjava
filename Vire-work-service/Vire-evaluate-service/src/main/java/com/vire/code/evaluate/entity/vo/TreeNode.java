package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 10:14
 */
@ApiModel("树结构")
public class TreeNode<T> {

    private Integer id;

    /**
     * 父级编码
     */
    @ApiModelProperty("父级id")
    private Integer parentId;

    /**
     * 节点值
     */
    private T nodeValue;

    /**
     * 子集合
     */
    @ApiModelProperty("子节点")
    private List<TreeNode<T>> children = new ArrayList<>();

    public void add(TreeNode<T> it) {
        this.children.add(it);
    }

    /**
     * 获取子树，找不到返回null
     *
     * @param id 子树根节点id
     */
    public TreeNode<T> subTree(Integer id) {
        //层序遍历
        ArrayDeque<TreeNode<T>> deque = new ArrayDeque<>();
        deque.add(this);
        while (!deque.isEmpty()) {
            TreeNode<T> node = deque.removeFirst();
            if (Objects.equals(node.getId(), id)) {
                return node;
            }
            List<TreeNode<T>> nodeChildren = node.getChildren();
            deque.addAll(nodeChildren);
        }
        return null;
    }

    public List<TreeNode<T>> toList() {
        ArrayList<TreeNode<T>> list = new ArrayList<>();
        list.add(this);
        for (TreeNode<T> child : children) {
            List<TreeNode<T>> nodes = child.toList();
            list.addAll(nodes);
        }
        return list;
    }

    public List<TreeNode<T>> toListFromParent(Integer parentId) {
        List<TreeNode<T>> allNodes = toList();
        Map<Integer, TreeNode<T>> treeNodeMap = allNodes.stream().collect(Collectors.toMap(TreeNode::getId, e -> e));
        TreeNode<T> parent = treeNodeMap.get(parentId);
        if (parent == null) {
            throw new RuntimeException("树结构解析异常，找不到父节点,parentId:" + parentId);
        }
        return parent.toList();
    }

    public Map<Integer, TreeNode<T>> toMap() {
        return toList().stream().collect(Collectors.toMap(TreeNode::getId, e -> e));
    }

    public List<T> toValueList() {
        List<TreeNode<T>> treeNodes = toList();
        return treeNodes.stream().map(TreeNode::getNodeValue).collect(Collectors.toList());
    }

    public List<T> toValueListFromParent(Integer parentId) {
        List<TreeNode<T>> treeNodes = toListFromParent(parentId);
        return treeNodes.stream().map(TreeNode::getNodeValue).collect(Collectors.toList());
    }

    //-------------------------


    public Integer getId() {
        return id;
    }

    public TreeNode<T> setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public TreeNode<T> setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public List<TreeNode<T>> getChildren() {
        return children;
    }

    public TreeNode<T> setChildren(List<TreeNode<T>> children) {
        this.children = children;
        return this;
    }

    public T getNodeValue() {
        return nodeValue;
    }

    public TreeNode<T> setNodeValue(T nodeValue) {
        this.nodeValue = nodeValue;
        return this;
    }

    @Override
    public String toString() {
        return "TreeNode{" +
                "id=" + id +
                ", parentId=" + parentId +
                ", children=" + children +
                ", nodeValue=" + nodeValue +
                '}';
    }
}
