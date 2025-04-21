package com.vire.code.base.entity.vo;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/20 13:49
 */
@Data
public class PageResult<T> {
    /**
     * 当前页数, 0表示第一页
     */
    private Long current;
    /**
     * 每页条数
     */
    private Long size;
    /**
     * 总条数
     */
    private Long total;
    /**
     * 总页数
     */
    private Long pages;
    /**
     * 数据
     */
    private List<T> records;

    private PageResult() {
    }

    /**
     * mybatis plus Page对象
     */
    public static <T> PageResult<T> fromPage(Page<T> page) {
        PageResult<T> resultPage = new PageResult<>();
        resultPage.current = page.getCurrent();
        resultPage.size = page.getSize();
        resultPage.total = page.getTotal();
        resultPage.pages = page.getPages();
        resultPage.records = page.getRecords();
        return resultPage;
    }

    public static <T, R> PageResult<R> fromPageGeneric(Page<T> page, Class<R> clazz) {
        PageResult<R> resultPage = new PageResult<>();
        resultPage.current = page.getCurrent();
        resultPage.size = page.getSize();
        resultPage.total = page.getTotal();
        resultPage.pages = page.getPages();
        resultPage.records = new ArrayList<>();
        return resultPage;
    }

    public static <T, R> PageResult<R> fromPageCopyData(Page<T> page, Class<R> newVoClass) {
        PageResult<R> resultPage = new PageResult<>();
        resultPage.current = page.getCurrent();
        resultPage.size = page.getSize();
        resultPage.total = page.getTotal();
        resultPage.pages = page.getPages();
        resultPage.records = BeanUtil.copyToList(page.getRecords(), newVoClass);
        return resultPage;
    }


    public static <T> PageResult<T> fromPageData(Long pageNum, Long pageSize, Long total, List<T> data) {
        PageResult<T> resultPage = new PageResult<>();
        resultPage.current = pageNum;
        resultPage.size = pageSize;
        resultPage.total = total;
        resultPage.pages = (total / pageSize) + 1;
        resultPage.records = data;
        return resultPage;
    }
}
