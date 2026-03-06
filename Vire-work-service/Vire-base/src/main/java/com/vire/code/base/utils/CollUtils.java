package com.vire.code.base.utils;

import cn.hutool.core.collection.CollUtil;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 集合工具类
 */
@Slf4j
public class CollUtils extends CollUtil {

    public static <T, K> Map<K, T> listToMap(List<T> list, Function<T, K> keyMapper) {
        if (isEmpty(list)) {
            return Collections.emptyMap();
        }
        try {
            return list.stream().collect(Collectors.toMap(keyMapper, Function.identity()));
        } catch (IllegalStateException e) {
            e.printStackTrace();
            throw new ServiceException("存在重复数据");
        }
    }

    public static <T, K, V> Map<K, V> listToMap(List<T> list, Function<T, K> keyMapper, Function<T, V> valueMapper) {
        if (isEmpty(list)) {
            return Collections.emptyMap();
        }
        try {
            return list.stream().collect(Collectors.toMap(
                    keyMapper,
                    valueMapper));
        } catch (IllegalStateException e) {
            e.printStackTrace();
            throw new ServiceException("存在重复数据");
        }
    }

    public static <T, K> Map<K, List<T>> groupBy(List<T> list, Function<T, K> classifier) {
        if (isEmpty(list)) {
            return Collections.emptyMap();
        }
        return list.stream().collect(Collectors.groupingBy(classifier));
    }

    public static <T> List<T> filterToList(Collection<T> collection, Predicate<T> predicate) {
        if (isEmpty(collection)) {
            return Collections.emptyList();
        }
        return collection.stream().filter(predicate).collect(Collectors.toList());
    }

    public static <T, R> List<R> mapToList(Collection<T> collection, Function<T, R> mapper) {
        if (isEmpty(collection)) {
            return Collections.emptyList();
        }
        return collection.stream().map(mapper).collect(Collectors.toList());
    }

    public static <T, R> Set<R> mapToSet(Collection<T> collection, Function<T, R> mapper) {
        if (isEmpty(collection)) {
            return Collections.emptySet();
        }
        return collection.stream().map(mapper).collect(Collectors.toSet());
    }

    public static <T, R> List<R> mapToListAndDistinct(Collection<T> collection, Function<T, R> mapper) {
        if (isEmpty(collection)) {
            return Collections.emptyList();
        }
        return collection.stream().map(mapper).distinct().collect(Collectors.toList());
    }

    public static <T> List<T> convert(T t) {
        if (Objects.isNull(t)) {
            return null;
        }
        return Collections.singletonList(t);
    }

    public static <T, K> List<T> diffByKey(Collection<T> source, Collection<T> target, Function<T, K> keyExtractor) {
        Set<K> targetKeys = target.stream()
                .map(keyExtractor)
                .collect(Collectors.toSet());

        return source.stream()
                .filter(e -> !targetKeys.contains(keyExtractor.apply(e)))
                .collect(Collectors.toList());
    }

    /**
     * 查询集合中某个字段重复数据
     *
     * @param collection
     * @param getNameFunc
     * @param <T>
     * @return
     */
    public static <T> List<T> findAllDuplicated(Collection<T> collection, Function<T, String> getNameFunc) {
        if (isEmpty(collection)) {
            return Collections.emptyList();
        }
        Map<String, Long> nameCount = collection.stream()
                .map(getNameFunc)
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));


        return collection.stream()
                .filter(t -> nameCount.get(getNameFunc.apply(t)) > 1)
                .collect(Collectors.toList());
    }

    public static <T, R> List<T> deduplicate(Collection<T> collection, Function<T, R> function) {
        if (isEmpty(collection)) {
            return Collections.emptyList();
        }
        Map<R, T> collectMap = collection.stream()
                .collect(Collectors.toMap(
                        function,
                        T -> T,
                        (old, newT) -> old
                ));
        return new ArrayList<>(collectMap.values());
    }

    /**
     * 根据集合中某个属性去重后返回原集合
     *
     * @param collection   集合
     * @param keyExtractor 属性提取器
     */
    public static <T, R> Collection<T> deduplicateByProperty(Collection<T> collection, Function<T, R> keyExtractor) {
        if (isEmpty(collection) || collection.size() <= 1) {
            return collection;
        }
        LinkedHashSet<R> keySet = new LinkedHashSet<>();
        LinkedHashSet<T> dedupElements = new LinkedHashSet<>();
        for (T t : collection) {
            if (Objects.isNull(t)) {
                continue;
            }
            R key = keyExtractor.apply(t);
            if (keySet.add(key)) {
                dedupElements.add(t);
            }
        }
        collection.clear();
        collection.addAll(dedupElements);
        return collection;
    }
}
