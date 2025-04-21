package com.vire.code.base.utils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/4 18:44
 */
public class TreeUtil {

    public static <T> void treeToList(List<T> roots, List<T> res, Function<T, List<T>> getChildren) {
        for (T root : roots) {
            treeToList(root, res, getChildren);
        }
    }

    public static <T> void treeToList(T root, List<T> res, Function<T, List<T>> getChildren) {
        res.add(root);
        List<T> children = getChildren.apply(root);
        for (T child : children) {
            treeToList(child, res, getChildren);
        }
    }

    public static <T> List<Node<T>> treeToList(List<Node<T>> roots) {
        ArrayList<Node<T>> res = new ArrayList<>();
        treeToList(roots, res, Node::getChildren);
        return res;
    }

    /**
     * 树结构转换
     */
    public static <T> List<Node<T>> listToTree(List<T> list, Function<T, Object> idMapper, Function<T, Object> parentIdMapper) {
        HashMap<T, Node<T>> valueMap = new HashMap<>();
        Map<Object, Node<T>> nodeMap = list.stream().collect(Collectors.toMap(idMapper, e -> {
            Node<T> node = new Node<>();
            Object id = idMapper.apply(e);
            Object parentId = parentIdMapper.apply(e);
            node.setId(id);
            node.setParentId(parentId);
            node.setNodeValue(e);
            valueMap.put(e, node);
            return node;
        }));

        List<Node<T>> roots = new ArrayList<>();
        //按顺序处理
        for (T t : list) {
            Node<T> node = valueMap.get(t);
            Object parentId = node.getParentId();
            if (parentId == null) {
                roots.add(node);
                continue;
            }
            Node<T> parent = nodeMap.get(parentId);
            if (parent != null) {
                parent.children.add(node);
            } else {
                //找不到父节点，放到根目录
                roots.add(node);
            }
        }
        return roots;
    }

    /**
     * 找到一个满足条件的子树
     */
    public static <T> Node<T> findSubTreeOne(List<Node<T>> roots, Predicate<T> findFunc) {
        if (roots == null) {
            return null;
        }
        for (Node<T> root : roots) {
            boolean test = findFunc.test(root.getNodeValue());
            if (test) {
                return root;
            }
            if (root.getChildren() != null) {
                Node<T> node = findSubTreeOne(root.getChildren(), findFunc);
                if (node != null) {
                    return node;
                }
            }
        }
        return null;
    }

    @Data
    public static class Node<T> {
        @JsonIgnore
        private Object id;
        @JsonIgnore
        private Object parentId;
        @JsonUnwrapped
        private T nodeValue;
        private List<Node<T>> children = new ArrayList<>();
    }
}
