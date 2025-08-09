package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.bean.BeanUtil;
import com.vire.code.exception.ServiceException;
import lombok.SneakyThrows;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Supplier;

public class BeanMainUtil {

    /**
     * list拷贝
     *
     * @param list 原始list
     * @param list1 目标list
     * @param supplier 目标类
     * @param <S>
     * @param <T>
     */
    public static <S, T> void copyPropertiesList(List<S> list, List<T> list1, Supplier<T> supplier) {
        for (S s : list) {
            T t = supplier.get();
            BeanUtil.copyProperties(s, t);
            list1.add(t);
        }
    }

    /**
     * 校验名称加copy
     *
     * @param checkName
     * @param nameList
     * @return
     */
    public static String checkName(String checkName, List<String> nameList) {
        String tarName = null;
        for (int i = 0; i < 10000; i++) {
            String name = checkName + "_copy" + (i + 1);

            if (CollectionUtils.isEmpty(nameList)) {
                tarName = name;
                break;
            }
            if (!nameList.contains(name)) {
                tarName = name;
                break;
            }
        }
        if (org.apache.commons.lang3.StringUtils.isEmpty(tarName)) {
            throw new ServiceException("校验当前名字为空");
        }
        return tarName;
    }

    /**
     * 实体类排除ID其他字段为空判断
     *
     * @param entity
     * @return
     */
    @SneakyThrows
    public static boolean isOnlyIdNotNull(Object entity) {
        Class<?> clazz = entity.getClass();
        Field[] fields = clazz.getDeclaredFields();
        boolean idExists = false;
        for (Field field : fields) {
            field.setAccessible(true);
            String name = field.getName();
            Object value = field.get(entity);
            if ("id".equals(name)) {
                idExists = value != null;
            } else {
                if (value != null) {
                    return false;
                }
            }
        }
        return idExists;
    }

}
