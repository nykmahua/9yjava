package com.vire.code.scenario.common.utils;

import java.util.List;

public interface TreeNode<K, T> {

    K getId();

    K getParentId();

    List<T> getChildren();

    void setChildren(List<T> children);

}
