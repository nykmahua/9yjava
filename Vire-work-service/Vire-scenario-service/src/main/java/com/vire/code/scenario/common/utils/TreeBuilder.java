package com.vire.code.scenario.common.utils;


import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public class TreeBuilder {

    public static <K, T extends TreeNode<K, T> & Comparable<T>> List<T> build(Collection<T> nodes) {
        if (nodes == null) {
            return new ArrayList<>();
        }

        Map<K, T> nodeMap = new HashMap<>();
        for (T node : nodes) {
            nodeMap.put(node.getId(), node);
        }

        List<T> rootNodes = new ArrayList<>();
        for (T node : nodes) {
            K parentId = node.getParentId();
            if (parentId == null
                    || (parentId instanceof String && parentId.toString().isEmpty())
                    || (parentId instanceof Number && (((Number) parentId).intValue() == 0))) {
                rootNodes.add(node);
            } else {
                T parentNode = nodeMap.get(node.getParentId());
                if (parentNode != null) {
                    List<T> children = Optional.ofNullable(parentNode.getChildren()).orElse(new ArrayList<>());
                    children.add(node);
                    parentNode.setChildren(children);
                }
            }
        }

        Collections.sort(rootNodes);

        return rootNodes;
    }

    public static <T, K> List<T> build(
            List<T> nodes,
            Function<T, K> getIdFunc,
            Function<T, K> getParentIdFunc,
            Function<T, List<T>> getChildrenFunc,
            BiConsumer<T, List<T>> setChildrenFunc
    ) {
        if (nodes == null) {
            return new ArrayList<>();
        }

        Map<K, T> nodeMap = new HashMap<>();
        for (T node : nodes) {
            K id = getIdFunc.apply(node);
            nodeMap.put(id, node);
        }

        List<T> rootNodes = new ArrayList<>();
        for (T node : nodes) {
            K parentId = getParentIdFunc.apply(node);
            if (parentId == null
                    || (parentId instanceof String && parentId.toString().isEmpty())
                    || (parentId instanceof Number && (((Number) parentId).intValue() == 0))) {
                rootNodes.add(node);
            } else {
                T parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    List<T> children = Optional.ofNullable(getChildrenFunc.apply(parentNode)).orElse(new ArrayList<>());
                    children.add(node);
                    setChildrenFunc.accept(parentNode, children);
                }
            }
        }

        return rootNodes;
    }

    public static <K, T extends TreeNode<K, T>> void walk(Collection<T> nodes, Consumer<T> consumer) {
        for (T node : nodes) {
            consumer.accept(node);
            List<T> children = node.getChildren();
            if (children != null) {
                walk(children, consumer);
            }
        }
    }
}