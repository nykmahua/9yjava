package com.vire.code.scenario.common.utils;


import java.util.*;
import java.util.function.Consumer;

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