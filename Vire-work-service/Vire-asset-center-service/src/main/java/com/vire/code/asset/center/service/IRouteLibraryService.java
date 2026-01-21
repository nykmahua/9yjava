package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.route.RouteLibraryAddForm;
import com.vire.code.asset.center.entity.form.route.RouteLibraryEditForm;
import com.vire.code.asset.center.entity.form.route.RouteLibrarySearchForm;
import com.vire.code.asset.center.entity.model.RouteLibrary;
import com.vire.code.asset.center.entity.vo.route.RouteLibraryVO;

import java.util.List;

/**
 * <p>
 * 路径规划表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
public interface IRouteLibraryService extends IService<RouteLibrary> {




    Page<RouteLibraryVO> selectPage(Page<RouteLibrary> page, RouteLibrarySearchForm routeLibrarySearchForm);

    /**
     * 查询路径规划列表数据
     * @param routeLibrarySearchForm 查询条件
     * @return
     */
    List<RouteLibraryVO> list(RouteLibrarySearchForm routeLibrarySearchForm);

    /**
     * 保存全局路径规划数据
     * @param routeLibraryAddForm 全局路径规划数据
     */
    void create(RouteLibraryAddForm routeLibraryAddForm);

    void editRoutePlan(RouteLibraryEditForm routeLibraryEditForm);

    void delete(Long id);

}