package com.vire.code.base.entity.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页实体类
 *
 * @author limeijin@vire.cn
 * @since 2024/8/6 15:37
 */
public class ResultPage<T> {
    private Long current;
    private Long size;
    private Long total;
    private Long pages;
    private List<T> data;

    private ResultPage() {
    }

    /**
     * mybatis plus Page对象
     */
    public static <T> ResultPage<T> fromPage(Page<T> page) {
        ResultPage<T> resultPage = new ResultPage<>();
        resultPage.current = page.getCurrent();
        resultPage.size = page.getSize();
        resultPage.total = page.getTotal();
        resultPage.pages = page.getPages();
        resultPage.data = page.getRecords();
        return resultPage;
    }

    public static <T, R> ResultPage<R> fromPage(Page<T> page, Class<R> clazz) {
        ResultPage<R> resultPage = new ResultPage<>();
        resultPage.current = page.getCurrent();
        resultPage.size = page.getSize();
        resultPage.total = page.getTotal();
        resultPage.pages = page.getPages();
        resultPage.data = new ArrayList<>();
        return resultPage;
    }

    /**
     * mybatis plus Page对象
     */
    public static <T, R> ResultPage<R> fromPage(Page<T> page, Function<T, R> function) {
        ResultPage<R> resultPage = new ResultPage<>();
        resultPage.current = page.getCurrent();
        resultPage.size = page.getSize();
        resultPage.total = page.getTotal();
        resultPage.pages = page.getPages();
        resultPage.data = page.getRecords().stream().map(function).collect(Collectors.toList());
        return resultPage;
    }

    /**
     * 已分页数据
     */
    public static <T> ResultPage<T> fromPageData(Long pageNum, Long pageSize, Long total, List<T> data) {
        ResultPage<T> resultPage = new ResultPage<>();
        resultPage.current = pageNum;
        resultPage.size = pageSize;
        resultPage.total = total;
        resultPage.pages = (total / pageSize) + 1;
        resultPage.data = data;
        return resultPage;
    }

    /**
     * 全量数据分页
     */
    public static <T> ResultPage<T> fromAllData(Long pageNum, Long pageSize, List<T> data) {
        ResultPage<T> resultPage = new ResultPage<>();
        resultPage.current = pageNum;
        resultPage.size = pageSize;
        resultPage.total = (long) data.size();
        resultPage.pages = (resultPage.total / pageSize) + 1;

        long start = pageSize * Math.max(pageNum - 1, 0);
        if (start >= data.size()) {
            data = new ArrayList<>();
        }
        long end = Math.min(pageNum * pageSize, data.size());
        resultPage.data = data.subList((int) start, (int) end);
        return resultPage;
    }

    public Long getCurrent() {
        return current;
    }

    public ResultPage<T> setCurrent(Long current) {
        this.current = current;
        return this;
    }

    public Long getSize() {
        return size;
    }

    public ResultPage<T> setSize(Long size) {
        this.size = size;
        return this;
    }

    public Long getTotal() {
        return total;
    }

    public ResultPage<T> setTotal(Long total) {
        this.total = total;
        return this;
    }

    public List<T> getData() {
        return data;
    }

    public ResultPage<T> setData(List<T> data) {
        this.data = data;
        return this;
    }

    public Long getPages() {
        return pages;
    }

    public void setPages(Long pages) {
        this.pages = pages;
    }
}
