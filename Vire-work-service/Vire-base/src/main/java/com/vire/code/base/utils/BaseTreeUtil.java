package com.vire.code.base.utils;

import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/4 18:03
 */
public class BaseTreeUtil {

    //树结构过滤
    public static <T> void filterTreeList(List<T> roots, Function<T, List<T>> getChildren, Predicate<T> filter) {
        filterTreeList(roots, getChildren, filter, false);
    }

    //树结构过滤
    public static <T> void filterTreeList(List<T> roots, Function<T, List<T>> getChildren, Predicate<T> filter, boolean includeChildren) {
        //搜索过滤
        Iterator<T> iterator = roots.iterator();
        while (iterator.hasNext()) {
            T t = iterator.next();
            List<T> children = getChildren.apply(t);
            boolean ok = filter.test(t);
            if (ok && includeChildren) {
                //不需要过滤子节点
                continue;
            }
            filterTreeList(children, getChildren, filter);
            ok = ok || children.size() > 0;
            if (ok) {
                continue;
            }
            iterator.remove();
        }
    }

    public static <T> void filterTreeNodeList(List<T> roots, Function<T, List<T>> getChildren, Predicate<T> filter) {
        //搜索过滤
        Iterator<T> iterator = roots.iterator();
        while (iterator.hasNext()) {
            T t = iterator.next();
            boolean ok = filter.test(t);
            if (ok) {
                List<T> children = getChildren.apply(t);
                filterTreeNodeList(children, getChildren, filter);
            } else {
                iterator.remove();
            }
        }
    }
}
