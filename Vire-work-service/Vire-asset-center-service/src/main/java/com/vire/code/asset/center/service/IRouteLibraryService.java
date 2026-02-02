package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.route.RouteLibraryAddForm;
import com.vire.code.asset.center.entity.form.route.RouteLibraryDeleteForm;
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


    /**
     * 查询路径规划列表数据-分页
     * @param page 分页数据
     * @param routeLibrarySearchForm 查询条件
     * @return 路径规划列表数据
     */
    Page<RouteLibraryVO> selectPage(Page<RouteLibrary> page, RouteLibrarySearchForm routeLibrarySearchForm);

    /**
     * 查询路径规划列表数据
     * @param routeLibrarySearchForm 查询条件
     * @return 路径规划列表数据
     */
    List<RouteLibraryVO> list(RouteLibrarySearchForm routeLibrarySearchForm);

    /**
     * 新增路径
     * @param routeLibraryAddForm 新增路径数据
     */
    void create(RouteLibraryAddForm routeLibraryAddForm);

    /**
     * 编辑路径
     * @param routeLibraryEditForm 编辑路径数据
     */
    void editRoutePlan(RouteLibraryEditForm routeLibraryEditForm);

    /**
     * 删除路径
     * @param routeLibraryDeleteForm 删除条件
     */
    void delete(RouteLibraryDeleteForm routeLibraryDeleteForm);

    /**
     * 批量删除路径库
     * @param routeLibraryDeleteForm 删除条件
     */
    void deleteBatch(RouteLibraryDeleteForm routeLibraryDeleteForm);
}