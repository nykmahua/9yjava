package com.vire.code.base.utils;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.exception.ServiceException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 通用分页 VO 转换工具
 */

public class PageConvertUtil<E,V> {

    public static <E,V> Page<V> autoConvert(Page<E> entityPage,Class<V> voClass) {
        return convert(entityPage, entity -> {
            try {
                return BeanUtil.toBean(entity,voClass);
            } catch (Exception e) {
                throw new ServiceException("分页VO转换失败");
            }
        });
    }

    public static <E,V> Page<V> convert(Page<E> entityPage, Function<E,V> converter) {
        Page<V> voPage = new Page<>();
        voPage.setCurrent(entityPage.getCurrent());
        voPage.setSize(entityPage.getSize());
        voPage.setTotal(entityPage.getTotal());
        voPage.setPages(entityPage.getPages());

        List<V> voList = new ArrayList<>();
        for (E entity : entityPage.getRecords()) {
            voList.add(converter.apply(entity));
        }
        voPage.setRecords(voList);
        return voPage;
    }
}
