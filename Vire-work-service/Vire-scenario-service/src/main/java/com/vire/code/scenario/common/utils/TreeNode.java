package com.vire.code.scenario.common.utils;

import java.util.List;

public interface TreeNode<K, T> extends Comparable<T> {

    K getId();

    K getParentId();

    List<T> getChildren();

    void setChildren(List<T> children);

    default int compareTo(T node) {
        return 0;
    }

}
