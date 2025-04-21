package com.vire.code.base.entity.req;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 用来封装请求参数
 * @author liaojc
 * @date 2024/8/30 8:56
 */
public class BaseQueryForm extends com.vire.code.entity.form.BaseQueryForm {

    public <T> Page<T> page(Class<T> clazz) {
        Page<T> page = new Page<T>();
        page.setCurrent(getCurrent());
        page.setSize(getSize());
        return page;
    }
}
