package com.vire.code.base.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Consumer;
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

    public static <T> void walk(List<T> roots, Function<T, List<T>> getChildren, Consumer<T> consumer) {
        for (T root : roots) {
            walk(root, getChildren, consumer);
        }
    }

    public static <T> void walk(T root, Function<T, List<T>> getChildren, Consumer<T> consumer) {
        consumer.accept(root);
        List<T> children = getChildren.apply(root);
        for (T child : children) {
            walk(child, getChildren, consumer);
        }
    }

    public static <T> void remove(List<T> roots, Function<T, List<T>> getChildren, Predicate<T> predicate) {
        Iterator<T> it = roots.iterator();
        while (it.hasNext()) {
            T root = it.next();
            if (predicate.test(root)) {
                it.remove();
                continue;
            }
            List<T> children = getChildren.apply(root);
            remove(children, getChildren, predicate);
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

    /**
     * 遍历树结构
     */
    public static <T> void walk(List<Node<T>> paramTree, BiFunction<List<Node<T>>, Node<T>, Boolean> func) {
        if (CollectionUtil.isEmpty(paramTree)) {
            return;
        }
        ArrayList<Node<T>> path = new ArrayList<>();
        for (Node<T> node : paramTree) {
            boolean walk = walkRecursive(node, path, func);
            if (!walk) {
                break;
            }
        }
    }

    private static <T> boolean walkRecursive(Node<T> root, List<Node<T>> path, BiFunction<List<Node<T>>, Node<T>, Boolean> func) {
        Boolean walk0 = func.apply(path, root);
        if (walk0 != null && !walk0) {
            return false;
        }
        if (CollectionUtil.isEmpty(root.getChildren())) {
            return true;
        }
        path.add(root);
        for (Node<T> child : root.getChildren()) {
            boolean walk = walkRecursive(child, path, func);
            if (!walk) {
                return false;
            }
        }
        return true;
    }

    @Data
    public static class Node<T> {
        @JsonIgnore
        private Object id;
        @JsonIgnore
        private Object parentId;
        @JsonIgnore
        private T nodeValue;

        @SuppressWarnings("unchecked")
        @JsonAnyGetter
        public Map<String, Object> anyGetter() {
            if (nodeValue instanceof Map) {
                return (Map<String, Object>) nodeValue;
            }
            return JacksonUtil.MAPPER.convertValue(nodeValue, Map.class);
        }

        private List<Node<T>> children = new ArrayList<>();

        public void addChild(Node<T> cloneChild) {
            if (CollectionUtils.isEmpty(children)) {
                children = new ArrayList<>();
            }
            children.add(cloneChild);
        }
    }
}
